package com.IMADWRGH.task_manager.dto.project;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDTO {

    private Long id;
    private String name;
    private String description;
    private Instant createdAt;
    private List<ProjectMemberDTO> members;
}
