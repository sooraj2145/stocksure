package com.sooraj.inventory_service.event;

import java.math.BigDecimal;

public record StockReserved(
        Long orderId,
        BigDecimal amount
) {
}
