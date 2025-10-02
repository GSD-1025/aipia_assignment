package com.ipia.assignment.DTO;

import com.ipia.assignment.Entity.Payment;
import com.ipia.assignment.Entity.PaymentMethod;
import com.ipia.assignment.Entity.PaymentStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PaymentResponse {
    private final Long paymentId;
    private final Long orderId;
    private final int price;
    private final PaymentMethod method;
    private final PaymentStatus status;
    private final LocalDateTime payDate;

    private PaymentResponse(Long paymentId, Long orderId, int price, PaymentMethod method, PaymentStatus status, LocalDateTime payDate) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.price = price;
        this.method = method;
        this.status = status;
        this.payDate = payDate;
    }

    public static PaymentResponse fromEntity(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getPrice(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getPayDate()
        );
    }

}
