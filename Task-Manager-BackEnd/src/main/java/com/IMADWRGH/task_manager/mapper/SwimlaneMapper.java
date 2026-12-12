package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneResponseDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneSummaryDTO;
import com.IMADWRGH.task_manager.entities.Swimlane;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {CardMapper.class})
public interface SwimlaneMapper {

    @Mapping(target = "order", source = "position")
    SwimlaneSummaryDTO toSummary(Swimlane swimlane);

    @Mapping(target = "order", source = "position")
    @Mapping(target = "board", ignore = true)
    SwimlaneResponseDTO toResponse(Swimlane swimlane);
}
