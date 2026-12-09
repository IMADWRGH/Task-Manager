package com.IMADWRGH.task_manager.dto.board;

import com.IMADWRGH.task_manager.entities.BoardRole;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBoardMemberRoleRequestDTO {

    @NotNull(message = "Role is required")
    private BoardRole role;
}
