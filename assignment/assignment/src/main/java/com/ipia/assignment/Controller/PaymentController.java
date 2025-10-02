package com.ipia.assignment.Controller;

import com.ipia.assignment.Service.PaymentService;
import com.ipia.assignment.DTO.PaymentRequest;
import com.ipia.assignment.DTO.PaymentResponse;
import com.ipia.assignment.Entity.Payment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentServ;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody @Valid PaymentRequest payment) {

        Long paymentId = paymentServ.processPayment(
                payment.getOrderId(),
                payment.getPrice(),
                payment.getMethod()
        );

        Payment savedPayment = paymentServ.selectById(paymentId)
                .orElseThrow(() -> new IllegalStateException("결제 처리 후 조회에 실패했습니다."));

        PaymentResponse response = PaymentResponse.fromEntity(savedPayment);

        return ResponseEntity
                .created(URI.create("/api/payments/" + paymentId))
                .body(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable Long paymentId) {

        Payment payment = paymentServ.selectById(paymentId)
                .orElseThrow(() -> new IllegalStateException("존재하지 않는 결제 ID입니다."));

        PaymentResponse response = PaymentResponse.fromEntity(payment);

        return ResponseEntity.ok(response);
    }
}
