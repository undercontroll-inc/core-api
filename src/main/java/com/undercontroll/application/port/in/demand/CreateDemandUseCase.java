package com.undercontroll.application.port.in.demand;

import com.undercontroll.application.dto.demand.DemandOutput;

public interface CreateDemandUseCase {

    DemandOutput execute(Integer orderId, Input input);

    record Input(Integer componentPartId, Long quantity) {
    }
}
