package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.demand.CreateDemandCommand;
import com.undercontroll.presentation.rest.request.demand.CreateDemandRequest;
import com.undercontroll.presentation.rest.response.demand.DemandDto;
import com.undercontroll.application.dto.demand.DemandOutput;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DemandDtoMapper {

    DemandDto toDto(DemandOutput output);

    CreateDemandCommand toInput(CreateDemandRequest request);
}
