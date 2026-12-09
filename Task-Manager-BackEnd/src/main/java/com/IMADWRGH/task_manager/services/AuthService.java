package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.auth.AuthResponseDTO;
import com.IMADWRGH.task_manager.dto.auth.LoginRequestDTO;
import com.IMADWRGH.task_manager.dto.auth.RefreshTokenRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserRegisterRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.ConflictException;
import com.IMADWRGH.task_manager.mapper.UserMapper;
import com.IMADWRGH.task_manager.repository.UserRepository;
import com.IMADWRGH.task_manager.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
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

        return buildAuthResponse(user);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return buildAuthResponse(user);
    }

    public AuthResponseDTO refresh(RefreshTokenRequestDTO request) {
        String email = jwtUtil.extractUsername(request.getRefreshToken());
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        if (!jwtUtil.isRefreshTokenValid(request.getRefreshToken(), email)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        return buildAuthResponse(user);
    }

    private AuthResponseDTO buildAuthResponse(User user) {
        UserResponseDTO userResponse = userMapper.toResponse(user);
        return AuthResponseDTO.builder()
                .accessToken(jwtUtil.generateAccessToken(user.getUsername()))
                .refreshToken(jwtUtil.generateRefreshToken(user.getUsername()))
                .user(userResponse)
                .build();
    }
}
