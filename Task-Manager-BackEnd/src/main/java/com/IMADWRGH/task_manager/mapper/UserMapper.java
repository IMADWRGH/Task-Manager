package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.user.UserRegisterRequestDTO;
import com.IMADWRGH.task_manager.dto.user.UserResponseDTO;
import com.IMADWRGH.task_manager.dto.user.UserSummaryDTO;
import com.IMADWRGH.task_manager.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserResponseDTO toResponse(User user);

    UserSummaryDTO toSummary(User user);

    User toEntity(UserRegisterRequestDTO request);
}
