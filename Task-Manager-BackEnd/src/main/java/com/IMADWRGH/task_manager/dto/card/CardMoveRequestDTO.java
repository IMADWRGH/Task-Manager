package com.IMADWRGH.task_manager.dto.card;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardMoveRequestDTO {

    @NotNull(message = "Target swimlane ID is required")
    private Long swimlaneId;

    @Min(value = 0, message = "Index must be zero or positive")
    @NotNull
    private Integer index;
}
