package com.undercontroll.application.dto.order;

import java.util.List;

public record UpdateOrderCommand(
        List<UpdateOrderAppliance> appliances,
        List<OrderPartInput> parts,
        String customerDescription,
        String technicalDescription
) {
}
