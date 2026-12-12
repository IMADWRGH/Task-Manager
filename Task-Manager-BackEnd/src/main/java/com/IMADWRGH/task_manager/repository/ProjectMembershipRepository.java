package com.IMADWRGH.task_manager.repository;

import com.IMADWRGH.task_manager.entities.ProjectMembership;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMembershipRepository extends JpaRepository<ProjectMembership, Long> {

    Optional<ProjectMembership> findByProjectIdAndUserId(Long projectId, Long userId);

    boolean existsByProjectIdAndUserId(Long projectId, Long userId);

    List<ProjectMembership> findAllByProjectIdOrderByIdAsc(Long projectId);

    long countByProjectIdAndRole(Long projectId, ProjectRole role);
}
