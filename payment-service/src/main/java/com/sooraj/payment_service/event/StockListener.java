package com.sooraj.payment_service.event;


import com.sooraj.payment_service.entity.Payment;
import com.sooraj.payment_service.entity.PaymentStatus;
import com.sooraj.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockListener {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, PaymentCompleted> kafkaTemplate;

    @KafkaListener(topics = "stock-reserved")
    public void onStockReserved(StockReserved event) {
        if(paymentRepository.existsByOrderId(event.orderId())){
            return;
        }
        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setAmount(event.amount());
        payment.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment);
        kafkaTemplate.send("payment-completed", String.valueOf(event.orderId()),new PaymentCompleted(event.orderId()));
    }
}
