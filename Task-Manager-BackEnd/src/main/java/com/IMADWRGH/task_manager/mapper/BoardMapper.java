package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.board.BoardMemberDTO;
import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.entities.Board;
import com.IMADWRGH.task_manager.entities.BoardMembership;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {UserMapper.class, SwimlaneMapper.class})
public interface BoardMapper {

    BoardSummaryDTO toSummary(Board board);

    @Mapping(target = "members", source = "memberships")
    BoardResponseDTO toResponse(Board board);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    BoardMemberDTO toMember(BoardMembership membership);
}
