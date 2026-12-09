package com.IMADWRGH.task_manager.dto.swimlane;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SwimlaneReorderRequestDTO {

    @NotEmpty(message = "Ordered swimlane IDs are required")
    private List<Long> orderedIds;
}
