package com.IMADWRGH.task_manager.mapper;

import com.IMADWRGH.task_manager.dto.label.LabelResponseDTO;
import com.IMADWRGH.task_manager.entities.Label;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LabelMapper {

    LabelResponseDTO toResponse(Label label);
}
