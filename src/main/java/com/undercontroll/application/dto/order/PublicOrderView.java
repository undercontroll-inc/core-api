package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PublicOrderView(
        String token,
        Integer orderNumber,
        String customerFirstName,
        Device device,
        OrderStatus status,
        String statusLabel,
        OrderOutcome outcome,
        List<TimelineEntry> timeline,
        String devicePhotoUrl,
        Budget budget,
        ApprovalDecision approvalDecision,
        Instant decidedAt,
        boolean canDecide,
        Shop shop
) {

    public record Device(String type, String brand, String model) {
    }

    public record TimelineEntry(String label, LocalDate date) {
    }

    public record Budget(Double laborTotal, Double partsTotal, Double discount, Double total, String warranty) {
    }

    public record Shop(String name, String phone, String phoneDigits, String whatsappUrl, String address, String hours) {
    }
}
