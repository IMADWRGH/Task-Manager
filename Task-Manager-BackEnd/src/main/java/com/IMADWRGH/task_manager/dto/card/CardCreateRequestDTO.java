package com.IMADWRGH.task_manager.dto.card;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardCreateRequestDTO {

    @NotBlank(message = "Card name is required")
    @Size(max = 100)
    private String name;

    private String content;

    private LocalDate dueDate;

    private Long assigneeId;

    private List<Long> labelIds;
}
