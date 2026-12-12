package com.IMADWRGH.task_manager.dto.project;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectUpdateRequestDTO {

    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;
}
