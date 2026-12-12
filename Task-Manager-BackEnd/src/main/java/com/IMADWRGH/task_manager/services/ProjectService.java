package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.project.AddProjectMemberRequestDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectMemberDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectResponseDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectSummaryDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectUpdateRequestDTO;
import com.IMADWRGH.task_manager.dto.project.UpdateProjectMemberRoleRequestDTO;
import com.IMADWRGH.task_manager.entities.Project;
import com.IMADWRGH.task_manager.entities.ProjectMembership;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.ConflictException;
import com.IMADWRGH.task_manager.exception.ForbiddenException;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.ProjectMapper;
import com.IMADWRGH.task_manager.repository.ProjectMembershipRepository;
import com.IMADWRGH.task_manager.repository.ProjectRepository;
import com.IMADWRGH.task_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepo;
    private final ProjectMembershipRepository membershipRepo;
    private final UserRepository userRepo;
    private final ProjectMapper projectMapper;

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsForUser(User user) {
        List<Project> projects = user.getRole() == Role.ADMIN
                ? projectRepo.findAllByOrderByIdDesc()
                : projectRepo.findAllByMemberships_UserIdOrderByIdDesc(user.getId());
        return projects.stream().map(projectMapper::toSummary).toList();
    }

    @Transactional
    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request, User user) {
        if (user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only managers or admins can create projects");
        }
        User owner = userRepo.findById(user.getId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + user.getId()));

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.addMembership(newMembership(owner, ProjectRole.OWNER));

        return projectMapper.toResponse(projectRepo.save(project));
    }

    @Transactional(readOnly = true)
    public ProjectResponseDTO getProject(Long projectId, User user) {
        return projectMapper.toResponse(requireProjectAccess(projectId, user));
    }

    @Transactional
    public ProjectSummaryDTO updateProject(Long projectId, ProjectUpdateRequestDTO request, User user) {
        Project project = requireProjectAccess(projectId, user, ProjectRole.OWNER);
        if (request.getName() != null && !request.getName().isBlank()) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        return projectMapper.toSummary(project);
    }

    @Transactional
    public void deleteProject(Long projectId, User user) {
        Project project = requireProjectAccess(projectId, user, ProjectRole.OWNER);
        projectRepo.delete(project);
    }

    // ---------------------------------------------------------------- members

    @Transactional(readOnly = true)
    public List<ProjectMemberDTO> getMembers(Long projectId, User user) {
        requireProjectAccess(projectId, user);
        return membershipRepo.findAllByProjectIdOrderByIdAsc(projectId).stream()
                .map(projectMapper::toMember)
                .toList();
    }

    @Transactional
    public ProjectMemberDTO addMember(Long projectId, AddProjectMemberRequestDTO request, User user) {
        Project project = requireProjectAccess(projectId, user, ProjectRole.OWNER);
        User member = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + request.getUserId()));

        if (membershipRepo.existsByProjectIdAndUserId(projectId, member.getId())) {
            throw new ConflictException("User is already a member of this project");
        }

        ProjectMembership membership = newMembership(member, request.getRole());
        project.addMembership(membership);
        projectRepo.save(project);
        return projectMapper.toMember(membership);
    }

    @Transactional
    public ProjectMemberDTO updateMemberRole(Long projectId, Long userId,
                                             UpdateProjectMemberRoleRequestDTO request, User user) {
        requireProjectAccess(projectId, user, ProjectRole.OWNER);
        ProjectMembership membership = membershipRepo.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found with id: " + userId));

        if (membership.getRole() == ProjectRole.OWNER && request.getRole() != ProjectRole.OWNER) {
            ensureNotLastOwner(projectId);
        }
        membership.setRole(request.getRole());
        return projectMapper.toMember(membership);
    }

    @Transactional
    public void removeMember(Long projectId, Long userId, User user) {
        requireProjectAccess(projectId, user, ProjectRole.OWNER);
        ProjectMembership membership = membershipRepo.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found with id: " + userId));

        if (membership.getRole() == ProjectRole.OWNER) {
            ensureNotLastOwner(projectId);
        }
        membershipRepo.delete(membership);
    }

    // ---------------------------------------------------------- authorization

    /**
     * Resolves a project the user may access and optionally enforces project roles.
     * Global ADMINs bypass membership checks. Non-members receive 404 (to avoid
     * leaking project existence); members lacking a required role get 403.
     */
    public Project requireProjectAccess(Long projectId, User user, ProjectRole... requiredRoles) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found with id: " + projectId));

        if (user.getRole() == Role.ADMIN) {
            return project;
        }

        ProjectMembership membership = membershipRepo.findByProjectIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new NotFoundException("Project not found with id: " + projectId));

        if (requiredRoles.length > 0 && !Arrays.asList(requiredRoles).contains(membership.getRole())) {
            throw new ForbiddenException("Insufficient project permissions");
        }
        return project;
    }

    public boolean isMember(Long userId, Long projectId) {
        return membershipRepo.existsByProjectIdAndUserId(projectId, userId);
    }

    private void ensureNotLastOwner(Long projectId) {
        if (membershipRepo.countByProjectIdAndRole(projectId, ProjectRole.OWNER) <= 1) {
            throw new ConflictException("A project must have at least one owner");
        }
    }

    private ProjectMembership newMembership(User user, ProjectRole role) {
        ProjectMembership membership = new ProjectMembership();
        membership.setUser(user);
        membership.setRole(role);
        return membership;
    }
}
