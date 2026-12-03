package com.undercontroll.application.port.in.demand;

import com.undercontroll.application.dto.demand.CreateDemandCommand;
import com.undercontroll.application.dto.demand.DemandOutput;

public interface CreateDemandUseCase {

    DemandOutput execute(Integer orderId, CreateDemandCommand input);

}
