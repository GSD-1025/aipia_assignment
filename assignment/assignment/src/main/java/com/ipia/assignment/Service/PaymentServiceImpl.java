package com.ipia.assignment.Service;

import com.ipia.assignment.DTO.PaymentResponse;
import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Exception.InvalidOrderStatusException;
import com.ipia.assignment.Exception.ResourceNotFoundException;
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
public class PaymentServiceImpl implements PaymentService {
    public final PaymentRepository paymentRepo;
    private final OrderRepository orderRepo;

    @Transactional
    public PaymentResponse processPayment(Long orderId, int price, PaymentMethod method){
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 주문입니다."));
        if (order.getStatus() != OrderStatus.WAITING) {
            throw new InvalidOrderStatusException("결제 처리가 불가능한 주문입니다. (상태: " + order.getStatus() + ")");
        }
        Payment payment = Payment.builder()
                .order(order)
                .price(price)
                .method(method) // CARD
                .status(PaymentStatus.COMPLETE)
                .payDate(LocalDateTime.now())
                .build();

        paymentRepo.save(payment);
        order.paid();

        return PaymentResponse.fromEntity(payment);
    }

    public void update(Payment payment){
        paymentRepo.save(payment);
    }

    @Override
    public Optional<Payment> selectById(Long paymentId) {
        return paymentRepo.findById(paymentId);
    }
}
