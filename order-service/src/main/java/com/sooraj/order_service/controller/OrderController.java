package com.sooraj.order_service.controller;


import com.sooraj.order_service.entity.Order;
import com.sooraj.order_service.entity.OrderStatus;
import com.sooraj.order_service.event.OrderCreated;
import com.sooraj.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderCreated> kafkaTemplate;

    @PostMapping
    public Order create(@RequestBody Order order) {
        order.setId(null);
        if(order.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity should be greater than 0");
        }
        order.setStatus(OrderStatus.PENDING);
        Order saved = orderRepository.save(order);
        kafkaTemplate.send("order-created", String.valueOf(saved.getId()), new OrderCreated(saved.getId(), saved.getMedicineId(), saved.getQuantity()));
        return saved;
    }

    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
