package com.sooraj.order_service.event;

public record OrderCreated(
        Long orderId,
        Long medicineId,
        int quantity
) {
}
