package com.undercontroll.infrastructure.ai;

public record OrderLine(
        Integer id,
        String status,
        String customer,
        String customerDescription,
        String technicalDescription,
        int itemCount
) {
}
