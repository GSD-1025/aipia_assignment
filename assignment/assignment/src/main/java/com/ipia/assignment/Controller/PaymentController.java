package com.ipia.assignment.Controller;

import com.ipia.assignment.Exception.ResourceNotFoundException;
import com.ipia.assignment.Service.PaymentService;
import com.ipia.assignment.DTO.PaymentRequest;
import com.ipia.assignment.DTO.PaymentResponse;
import com.ipia.assignment.Entity.Payment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentServ;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody @Valid PaymentRequest payment) {

        PaymentResponse response = paymentServ.processPayment(
                payment.getOrderId(),
                payment.getPrice(),
                payment.getMethod()
        );

        return ResponseEntity
                .created(URI.create("/api/payments/" + response.getPaymentId()))
                .body(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable Long paymentId) {

        Payment payment = paymentServ.selectById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 결제 ID입니다."));

        PaymentResponse response = PaymentResponse.fromEntity(payment);

        return ResponseEntity.ok(response);
    }
}
