package com.sooraj.inventory_service.event;

import com.sooraj.inventory_service.entity.Medicine;
import com.sooraj.inventory_service.repository.MedicineRepository;
import com.sooraj.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class OrderListener {

    private final InventoryService inventoryService;
    private final MedicineRepository medicineRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-created")
    public void onOrderCreated(OrderCreated event) {

        boolean reserved = inventoryService.reserve(
                event.orderId(),
                event.medicineId(),
                event.quantity()
        );

        if(!reserved) {
            kafkaTemplate.send("stock-rejected", String.valueOf(event.orderId()), new StockRejected(event.orderId()));

            return;
        }

        Medicine medicine = medicineRepository.findById(event.medicineId()).orElseThrow();

        BigDecimal amount = medicine.getPrice().multiply(BigDecimal.valueOf(event.quantity()));

        kafkaTemplate.send("stock-reserved", String.valueOf(event.orderId()), new StockReserved(event.orderId(), amount));
    }

    @KafkaListener(topics = "payment-failed")
    public void onPaymentFailed(PaymentFailed event) {
        inventoryService.release(event.orderId());
    }
}
