package com.undercontroll.application.controller.impl;

import com.undercontroll.application.dto.component.ComponentDto;
import com.undercontroll.application.controller.ComponentApi;
import com.undercontroll.application.dto.component.RegisterComponentRequest;
import com.undercontroll.application.dto.component.UpdateComponentRequest;
import com.undercontroll.application.mapper.ComponentPartDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.undercontroll.application.port.in.component.UpdateComponentUseCase;
import com.undercontroll.application.port.in.component.DeleteComponentUseCase;
import com.undercontroll.application.port.in.component.GetComponentByIdUseCase;
import com.undercontroll.application.port.in.component.GetComponentsUseCase;
import com.undercontroll.application.port.in.component.RegisterComponentUseCase;

@RestController
@RequiredArgsConstructor
public class ComponentController implements ComponentApi {

    private final RegisterComponentUseCase registerComponentPort;
    private final GetComponentsUseCase getComponentsPort;
    private final GetComponentByIdUseCase getComponentByIdPort;
    private final UpdateComponentUseCase updateComponentPort;
    private final DeleteComponentUseCase deleteComponentPort;
    private final ComponentPartDtoMapper mapper;

    @Override
    public ResponseEntity<ComponentDto> register(RegisterComponentRequest request) {
        return ResponseEntity.status(201).body(mapper.toDto(registerComponentPort.execute(mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<List<ComponentDto>> findAll(String category, String name) {
        return ResponseEntity.ok(getComponentsPort.execute(category, name).stream().map(mapper::toDto).toList());
    }

    @Override
    public ResponseEntity<ComponentDto> getById(Integer componentId) {
        return getComponentByIdPort.execute(componentId)
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<ComponentDto> updateComponent(UpdateComponentRequest request, Integer componentId) {
        return ResponseEntity.ok(mapper.toDto(updateComponentPort.execute(componentId, mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<Void> deleteComponent(Integer componentId) {
        deleteComponentPort.execute(componentId);
        return ResponseEntity.noContent().build();
    }
}
