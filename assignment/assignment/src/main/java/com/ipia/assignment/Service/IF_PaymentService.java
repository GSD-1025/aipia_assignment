package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Payment;
import com.ipia.assignment.Entity.PaymentMethod;

import java.util.Optional;

public interface IF_PaymentService {
    public Long processPayment(Long orderId, int price, PaymentMethod method);

    public void update(Payment payment);

    Optional<Payment> selectById(Long paymentId);
}
