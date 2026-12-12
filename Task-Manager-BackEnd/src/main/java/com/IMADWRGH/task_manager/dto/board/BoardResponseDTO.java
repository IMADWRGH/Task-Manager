package com.IMADWRGH.task_manager.dto.board;

import com.IMADWRGH.task_manager.dto.project.ProjectMemberDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneResponseDTO;
import lombok.*;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponseDTO {

    private Long id;
    private String name;
    private Long projectId;
    private String projectName;
    private List<ProjectMemberDTO> members;     // Members inherited from the parent project
    private List<SwimlaneResponseDTO> swimlanes;
}
