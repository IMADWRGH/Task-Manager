package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.project.ProjectMemberDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectResponseDTO;
import com.IMADWRGH.task_manager.dto.project.ProjectSummaryDTO;
import com.IMADWRGH.task_manager.entities.Project;
import com.IMADWRGH.task_manager.entities.ProjectMembership;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProjectMapper {

    @Mapping(target = "members", source = "memberships")
    ProjectResponseDTO toResponse(Project project);

    ProjectSummaryDTO toSummary(Project project);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    ProjectMemberDTO toMember(ProjectMembership membership);
}
