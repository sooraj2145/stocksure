package com.sooraj.payment_service.event;


import com.sooraj.payment_service.entity.Payment;
import com.sooraj.payment_service.entity.PaymentStatus;
import com.sooraj.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class StockListener {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "stock-reserved")
    public void onStockReserved(StockReserved event) {
        if(paymentRepository.existsByOrderId(event.orderId())){
            return;
        }

        boolean declined = event.amount().compareTo(new BigDecimal("100")) > 0;

        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setAmount(event.amount());
        payment.setStatus(declined ? PaymentStatus.FAILED : PaymentStatus.COMPLETED);
        paymentRepository.save(payment);

        if(declined) {
            kafkaTemplate.send("payment-failed", String.valueOf(event.orderId()), new PaymentFailed(event.orderId()));
        } else {
            kafkaTemplate.send("payment-completed", String.valueOf(event.orderId()), new PaymentCompleted(event.orderId()));
        }
    }

}
