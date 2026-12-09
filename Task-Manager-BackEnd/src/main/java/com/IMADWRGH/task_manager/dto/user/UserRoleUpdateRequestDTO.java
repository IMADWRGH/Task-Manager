package com.IMADWRGH.task_manager.dto.user;

import com.IMADWRGH.task_manager.entities.Role;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleUpdateRequestDTO {

    @NotNull(message = "Role is required")
    private Role role;
}
