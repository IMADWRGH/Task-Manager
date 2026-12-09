package com.IMADWRGH.task_manager.dto.board;

import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneSummaryDTO;
import lombok.*;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponseDTO {

    private Long id;
    private String name;
    private List<BoardMemberDTO> members;       // Members with their board role
    private List<SwimlaneSummaryDTO> swimlanes;
}
