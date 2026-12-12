package com.IMADWRGH.task_manager.dto.project;

import com.IMADWRGH.task_manager.entities.ProjectRole;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProjectMemberRoleRequestDTO {

    @NotNull(message = "Role is required")
    private ProjectRole role;
}
