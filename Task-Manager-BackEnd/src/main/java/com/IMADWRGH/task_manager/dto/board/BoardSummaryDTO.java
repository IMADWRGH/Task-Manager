package com.IMADWRGH.task_manager.dto.board;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardSummaryDTO {

    private Long id;
    private String name;
    private Long projectId;
    private String projectName;
}
