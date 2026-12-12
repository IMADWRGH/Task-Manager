package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.dto.user.UserRoleUpdateRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserSummaryDTO;
import com.IMADWRGH.task_manager.dto.user.UserUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.ConflictException;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.UserMapper;
import com.IMADWRGH.task_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(User user) {
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponseDTO updateCurrentUser(User user, UserUpdateRequestDTO request) {
        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && !request.getEmail().equalsIgnoreCase(user.getUsername())) {
            if (userRepo.existsByEmail(request.getEmail())) {
                throw new ConflictException("Email is already registered");
            }
            user.setEmail(request.getEmail());
        }
        return userMapper.toResponse(userRepo.save(user));
    }

    // -------------------------------------------------------------- admin ops

    @Transactional(readOnly = true)
    public List<UserSummaryDTO> searchUsers(String query) {
        if (query == null || query.trim().length() < 2) {
            return List.of();
        }
        return userRepo.search(query.trim(), PageRequest.of(0, 10)).stream()
                .map(userMapper::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepo.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponseDTO updateUserRole(Long userId, UserRoleUpdateRequestDTO request) {
        User user = findUserOrThrow(userId);
        user.setRole(request.getRole());
        return userMapper.toResponse(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = findUserOrThrow(userId);
        userRepo.delete(user);
    }

    private User findUserOrThrow(Long userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));
    }
}
