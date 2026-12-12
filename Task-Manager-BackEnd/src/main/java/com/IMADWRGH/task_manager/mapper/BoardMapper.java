package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.entities.Board;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {SwimlaneMapper.class, ProjectMapper.class})
public interface BoardMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    BoardSummaryDTO toSummary(Board board);

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    @Mapping(target = "members", source = "project.memberships")
    BoardResponseDTO toResponse(Board board);
}
