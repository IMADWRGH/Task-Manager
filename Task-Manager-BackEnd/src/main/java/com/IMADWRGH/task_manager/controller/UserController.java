package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.dto.user.UserSummaryDTO;
import com.IMADWRGH.task_manager.dto.user.UserUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/search")
    public List<UserSummaryDTO> searchUsers(@RequestParam("q") String query) {
        return userService.searchUsers(query);
    }

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(@AuthenticationPrincipal User user) {
        return userService.getCurrentUser(user);
    }

    @PutMapping("/me")
    public UserResponseDTO updateCurrentUser(@Valid @RequestBody UserUpdateRequestDTO request,
                                             @AuthenticationPrincipal User user) {
        return userService.updateCurrentUser(user, request);
    }
}
