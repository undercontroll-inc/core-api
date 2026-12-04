package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.response.order.PublicOrderDto;
import com.undercontroll.presentation.rest.mapper.OrderDtoMapper;
import com.undercontroll.application.port.in.order.GetPublicOrderUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PublicOrderRestController implements PublicOrderApi {

    private final GetPublicOrderUseCase getPublicOrderPort;
    private final OrderDtoMapper mapper;

    @Override
    public ResponseEntity<PublicOrderDto> get(String token) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mapper.toDto(getPublicOrderPort.execute(token)));
    }
}
