package com.undercontroll.domain.model.chat;

import java.time.LocalDateTime;
import java.util.List;

public record ShopSnapshot(
        List<RepairFact> openRepairs,
        List<RepairFact> readyForPickup,
        List<StockFact> lowStockParts,
        List<DemandFact> pendingParts,
        String lastAnnouncementTitle,
        long openTotal,
        long pickupTotal,
        LocalDateTime takenAt
) {

    public ShopSnapshot(
            List<RepairFact> openRepairs,
            List<RepairFact> readyForPickup,
            List<StockFact> lowStockParts,
            List<DemandFact> pendingParts,
            String lastAnnouncementTitle
    ) {
        this(openRepairs, readyForPickup, lowStockParts, pendingParts, lastAnnouncementTitle,
                openRepairs.size(), readyForPickup.size(), null);
    }

    public boolean moreOpen() {
        return openTotal > openRepairs.size();
    }

    public boolean morePickup() {
        return pickupTotal > readyForPickup.size();
    }

    public static ShopSnapshot empty() {
        return new ShopSnapshot(List.of(), List.of(), List.of(), List.of(), null);
    }
}
