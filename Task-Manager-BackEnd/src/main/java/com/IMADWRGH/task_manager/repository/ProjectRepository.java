package com.IMADWRGH.task_manager.repository;

import com.IMADWRGH.task_manager.entities.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findAllByOrderByIdDesc();

    List<Project> findAllByMemberships_UserIdOrderByIdDesc(Long userId);
}
