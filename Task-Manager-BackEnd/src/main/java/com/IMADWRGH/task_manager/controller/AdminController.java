package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.dto.user.UserRoleUpdateRequestDTO;
import com.IMADWRGH.task_manager.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * System-level administration. Every endpoint requires the global {@code ADMIN} role.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public List<UserResponseDTO> getUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/users/{id}/role")
    public UserResponseDTO updateUserRole(@PathVariable Long id,
                                          @Valid @RequestBody UserRoleUpdateRequestDTO request) {
        return userService.updateUserRole(id, request);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
