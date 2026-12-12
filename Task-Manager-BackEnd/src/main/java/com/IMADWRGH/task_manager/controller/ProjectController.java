package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.board.BoardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.dto.project.AddProjectMemberRequestDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectMemberDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectResponseDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectSummaryDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectUpdateRequestDTO;
import com.IMADWRGH.task_manager.dto.project.UpdateProjectMemberRoleRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.BoardService;
import com.IMADWRGH.task_manager.services.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final BoardService boardService;

    @GetMapping
    public List<ProjectSummaryDTO> getProjects(@AuthenticationPrincipal User user) {
        return projectService.getProjectsForUser(user);
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody ProjectCreateRequestDTO request,
                                                           @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request, user));
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO getProject(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return projectService.getProject(id, user);
    }

    @PutMapping("/{id}")
    public ProjectSummaryDTO updateProject(@PathVariable Long id,
                                           @Valid @RequestBody ProjectUpdateRequestDTO request,
                                           @AuthenticationPrincipal User user) {
        return projectService.updateProject(id, request, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id, @AuthenticationPrincipal User user) {
        projectService.deleteProject(id, user);
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------- members

    @GetMapping("/{id}/members")
    public List<ProjectMemberDTO> getMembers(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return projectService.getMembers(id, user);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ProjectMemberDTO> addMember(@PathVariable Long id,
                                                      @Valid @RequestBody AddProjectMemberRequestDTO request,
                                                      @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addMember(id, request, user));
    }

    @PutMapping("/{id}/members/{userId}")
    public ProjectMemberDTO updateMemberRole(@PathVariable Long id,
                                             @PathVariable Long userId,
                                             @Valid @RequestBody UpdateProjectMemberRoleRequestDTO request,
                                             @AuthenticationPrincipal User user) {
        return projectService.updateMemberRole(id, userId, request, user);
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id,
                                             @PathVariable Long userId,
                                             @AuthenticationPrincipal User user) {
        projectService.removeMember(id, userId, user);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------- boards

    @GetMapping("/{id}/boards")
    public List<BoardSummaryDTO> getBoards(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return boardService.getBoardsForProject(id, user);
    }

    @PostMapping("/{id}/boards")
    public ResponseEntity<BoardResponseDTO> createBoard(@PathVariable Long id,
                                                        @Valid @RequestBody BoardCreateRequestDTO request,
                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boardService.createBoard(id, request, user));
    }
}
