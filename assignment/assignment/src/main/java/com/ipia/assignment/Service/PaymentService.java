package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Repository.OrderRepository;
import com.ipia.assignment.Repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;


@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PaymentService implements IF_PaymentService{
    public final PaymentRepository paymentRepo;
    private final OrderRepository orderRepo;

    @Transactional
    public Long processPayment(Long orderId, int price, PaymentMethod method){
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("존재하지 않는 주문입니다."));
        if (order.getStatus() != OrderStatus.WAITING) {
            throw new IllegalStateException("결제 처리가 불가능한 주문입니다. (상태: " + order.getStatus() + ")");
        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPrice(price);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.COMPLETE);
        payment.setPayDate(LocalDateTime.now());

        paymentRepo.save(payment);
        order.setStatus(OrderStatus.PAID);

        return payment.getId();
    }

    public void update(Payment payment){
        paymentRepo.save(payment);
    }

    @Override
    public Optional<Payment> selectById(Long paymentId) {
        return paymentRepo.findById(paymentId);
    }
}
