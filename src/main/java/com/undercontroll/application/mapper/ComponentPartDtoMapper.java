package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.component.ComponentDto;
import com.undercontroll.application.dto.component.RegisterComponentRequest;
import com.undercontroll.application.dto.component.UpdateComponentRequest;
import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.port.in.component.RegisterComponentUseCase;
import com.undercontroll.application.port.in.component.UpdateComponentUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ComponentPartDtoMapper {

    ComponentDto toDto(ComponentOutput output);

    RegisterComponentUseCase.Input toInput(RegisterComponentRequest request);

    UpdateComponentUseCase.Input toInput(UpdateComponentRequest request);
}
