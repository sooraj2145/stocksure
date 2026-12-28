package com.sooraj.payment_service.repository;

import com.sooraj.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {

    boolean existsByOrderId(Long orderId);
}
