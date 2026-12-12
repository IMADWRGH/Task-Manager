package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.card.CardResponseDTO;
import com.IMADWRGH.task_manager.dto.card.CardSummaryDTO;
import com.IMADWRGH.task_manager.entities.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CardMapper {

    @Mapping(target = "order", source = "position")
    @Mapping(target = "swimlane.id", source = "swimlane.id")
    @Mapping(target = "swimlane.name", source = "swimlane.name")
    @Mapping(target = "swimlane.order", source = "swimlane.position")
    CardResponseDTO toResponse(Card card);

    @Mapping(target = "order", source = "position")
    CardSummaryDTO toSummary(Card card);
}
