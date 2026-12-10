package com.IMADWRGH.task_manager.dto.card;

import com.IMADWRGH.task_manager.dto.label.LabelResponseDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneSummaryDTO;
import com.IMADWRGH.task_manager.dto.user.UserSummaryDTO;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardResponseDTO {

    private Long id;
    private String name;
    private String content;
    private Integer order;
    private LocalDate dueDate;
    private UserSummaryDTO assignee;
    private List<LabelResponseDTO> labels;
    private SwimlaneSummaryDTO swimlane;
}
