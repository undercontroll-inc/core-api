package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.component.ComponentDto;
import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.dto.component.RegisterComponentCommand;
import com.undercontroll.application.dto.component.RegisterComponentRequest;
import com.undercontroll.application.dto.component.UpdateComponentCommand;
import com.undercontroll.application.dto.component.UpdateComponentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ComponentPartDtoMapper {

    ComponentDto toDto(ComponentOutput output);

    RegisterComponentCommand toInput(RegisterComponentRequest request);

    UpdateComponentCommand toInput(UpdateComponentRequest request);
}
