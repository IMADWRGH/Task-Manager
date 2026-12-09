package com.IMADWRGH.task_manager.dto.board;

import com.IMADWRGH.task_manager.entities.BoardRole;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardMemberDTO {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private BoardRole role;
}
