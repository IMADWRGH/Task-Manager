package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.auth.AuthResponseDTO;
import com.IMADWRGH.task_manager.dto.auth.LoginRequestDTO;
import com.IMADWRGH.task_manager.dto.auth.RefreshTokenRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserRegisterRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.entities.RefreshToken;
import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.ConflictException;
import com.IMADWRGH.task_manager.mapper.UserMapper;
import com.IMADWRGH.task_manager.repository.RefreshTokenRepository;
import com.IMADWRGH.task_manager.repository.UserRepository;
import com.IMADWRGH.task_manager.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshTokenRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponseDTO register(UserRegisterRequestDTO request) {
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email is already registered");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmailVerified(true);
        user.setRole(Role.USER);
        userRepo.save(user);

        return issueTokens(user, null);
    }

    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return issueTokens(user, null);
    }

    @Transactional
    public AuthResponseDTO refresh(RefreshTokenRequestDTO request) {
        Claims claims;
        try {
            claims = jwtUtil.parseRefreshTokenClaims(request.getRefreshToken());
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        RefreshToken stored = refreshTokenRepo.findByTokenHash(sha256(request.getRefreshToken()))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        // A revoked token being presented again signals replay/theft: kill the whole session chain.
        if (stored.isRevoked()) {
            refreshTokenRepo.revokeAllByUser(stored.getUser());
            throw new BadCredentialsException("Refresh token has been revoked");
        }

        if (!stored.getExpiresAt().isAfter(Instant.now())) {
            throw new BadCredentialsException("Refresh token has expired");
        }

        if (!stored.getUser().getUsername().equals(claims.getSubject())) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        return issueTokens(stored.getUser(), stored);
    }

    @Transactional
    public void logout(RefreshTokenRequestDTO request) {
        refreshTokenRepo.findByTokenHash(sha256(request.getRefreshToken()))
                .ifPresent(token -> {
                    if (!token.isRevoked()) {
                        token.setRevoked(true);
                        refreshTokenRepo.save(token);
                    }
                });
    }

    /**
     * Generates a fresh access/refresh pair, persists the refresh token (hashed),
     * and — when rotating — marks the previous token as revoked.
     */
    private AuthResponseDTO issueTokens(User user, RefreshToken replaced) {
        String accessToken = jwtUtil.generateAccessToken(user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        Claims claims = jwtUtil.parseRefreshTokenClaims(refreshToken);
        String jti = claims.getId();

        RefreshToken entity = new RefreshToken();
        entity.setJti(jti);
        entity.setTokenHash(sha256(refreshToken));
        entity.setUser(user);
        entity.setExpiresAt(claims.getExpiration().toInstant());
        entity.setCreatedAt(Instant.now());
        entity.setRevoked(false);
        refreshTokenRepo.save(entity);

        if (replaced != null) {
            replaced.setRevoked(true);
            replaced.setReplacedByJti(jti);
            refreshTokenRepo.save(replaced);
        }

        UserResponseDTO userResponse = userMapper.toResponse(user);
        return AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userResponse)
                .build();
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }
}
