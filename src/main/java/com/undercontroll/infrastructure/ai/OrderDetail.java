package com.undercontroll.infrastructure.ai;

import java.util.List;

public record OrderDetail(OrderLine order, List<ItemLine> items, List<DemandLine> demands, Double total, String store) {
}
