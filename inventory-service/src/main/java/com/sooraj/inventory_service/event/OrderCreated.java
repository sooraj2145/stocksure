package com.sooraj.inventory_service.event;

public record OrderCreated(
        Long orderId,
        Long medicineId,
        int quantity
) {

}
