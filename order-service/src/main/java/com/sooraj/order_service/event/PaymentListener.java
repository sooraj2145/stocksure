package com.sooraj.order_service.event;


import com.sooraj.order_service.entity.Order;
import com.sooraj.order_service.entity.OrderStatus;
import com.sooraj.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class PaymentListener {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-completed")
    @Transactional
    public void onPaymentCompleted(PaymentCompleted event) {
        Order order = orderRepository.findById(event.orderId()).orElseThrow();

        if(order.getStatus() == OrderStatus.PENDING){
            order.setStatus(OrderStatus.CONFIRMED);
        }
    }

    @KafkaListener(topics = "stock-rejected")
    @Transactional
    public void onStockRejected(StockRejected event) {
        Order order = orderRepository.findById(event.orderId()).orElseThrow();

        if(order.getStatus() == OrderStatus.PENDING){
            order.setStatus(OrderStatus.CANCELLED);
        }
    }

    @KafkaListener(topics = "payment-failed")
    @Transactional
    public void onPaymentFailed(PaymentFailed event) {
        Order order = orderRepository.findById(event.orderId()).orElseThrow();
        if(order.getStatus() == OrderStatus.PENDING){
            order.setStatus(OrderStatus.CANCELLED);
        }
    }
}
