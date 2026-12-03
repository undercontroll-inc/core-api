package com.undercontroll.application.controller.impl;

import com.undercontroll.application.controller.DemandApi;
import com.undercontroll.application.dto.demand.CreateDemandRequest;
import com.undercontroll.application.dto.demand.DemandDto;
import com.undercontroll.application.mapper.DemandDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.undercontroll.application.port.in.demand.DeleteAllDemandsByOrderUseCase;
import com.undercontroll.application.port.in.demand.GetDemandsUseCase;
import com.undercontroll.application.port.in.demand.DeleteDemandUseCase;
import com.undercontroll.application.port.in.demand.CreateDemandUseCase;

@RestController
@RequiredArgsConstructor
public class DemandController implements DemandApi {

    private final CreateDemandUseCase createDemandPort;
    private final GetDemandsUseCase getDemandsPort;
    private final DeleteDemandUseCase deleteDemandPort;
    private final DeleteAllDemandsByOrderUseCase deleteAllDemandsByOrderPort;
    private final DemandDtoMapper mapper;

    @Override
    public ResponseEntity<DemandDto> createDemand(Integer orderId, CreateDemandRequest request) {
        return ResponseEntity.status(201).body(mapper.toDto(createDemandPort.execute(orderId, mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<List<DemandDto>> getDemands(Integer orderId, Integer componentId) {
        return ResponseEntity.ok(getDemandsPort.execute(orderId, componentId).stream().map(mapper::toDto).toList());
    }

    @Override
    public ResponseEntity<Void> deleteDemand(Integer orderId, Integer demandId) {
        deleteDemandPort.execute(demandId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteAllDemands(Integer orderId) {
        deleteAllDemandsByOrderPort.execute(orderId);
        return ResponseEntity.noContent().build();
    }
}
