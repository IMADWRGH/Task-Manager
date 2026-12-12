package com.IMADWRGH.task_manager.dto.project;

import com.IMADWRGH.task_manager.entities.ProjectRole;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddProjectMemberRequestDTO {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Role is required")
    private ProjectRole role;
}
