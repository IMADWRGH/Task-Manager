package com.IMADWRGH.task_manager.dto.project;

import com.IMADWRGH.task_manager.entities.ProjectRole;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberDTO {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private ProjectRole role;
}
