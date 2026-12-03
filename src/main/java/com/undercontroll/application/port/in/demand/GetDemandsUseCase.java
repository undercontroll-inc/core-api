package com.undercontroll.application.port.in.demand;

import java.util.List;
import com.undercontroll.application.dto.demand.DemandOutput;

public interface GetDemandsUseCase {
    List<DemandOutput> execute(Integer orderId, Integer componentId);
}
