package com.undercontroll.application.port.in.order;

import java.util.List;
import com.undercontroll.application.dto.order.OrderPartInput;
import com.undercontroll.application.dto.order.OrderOutput;

public interface UpdateOrderUseCase {

    OrderOutput execute(Integer orderId, Input input);

    record Input(
            List<Appliance> appliances,
            List<OrderPartInput> parts,
            String customerDescription,
            String technicalDescription
    ) {
    }

    record Appliance(
            Integer id,
            String type,
            String brand,
            String model,
            String volt,
            String series,
            Double laborValue
    ) {
    }
}
