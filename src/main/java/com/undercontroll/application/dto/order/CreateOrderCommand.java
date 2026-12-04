package com.undercontroll.application.dto.order;

import java.util.List;

public record CreateOrderCommand(
        Integer userId,
        List<CreateOrderAppliance> appliances,
        List<OrderPartInput> parts,
        Double discount,
        String receivedAt,
        String deadline,
        String customerDescription,
        String technicalDescription,
        String status,
        boolean returnGuarantee,
        boolean fabricGuarantee,
        String nf
) {
}
