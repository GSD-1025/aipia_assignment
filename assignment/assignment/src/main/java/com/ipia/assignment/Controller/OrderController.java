package com.ipia.assignment.Controller;

import com.ipia.assignment.Exception.ResourceNotFoundException;
import com.ipia.assignment.Service.OrderService;
import com.ipia.assignment.DTO.OrderRequest;
import com.ipia.assignment.DTO.OrderResponse;
import com.ipia.assignment.Entity.Order; // Order 엔티티 임포트 필요 (조회 시 사용)

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RequiredArgsConstructor
@RestController // REST API를 위해 @Controller 대신 @RestController를 사용합니다.
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderServ;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid OrderRequest order) {

        OrderResponse response = orderServ.createOrder(order.getMemberId(), order.getContent());

        return ResponseEntity
                .created(URI.create("/api/orders/" + response.getOrderId()))
                .body(response);
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId) {
        orderServ.cancelOrder(orderId);

        Order canceledOrder = orderServ.selectById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("취소된 주문 조회에 실패했습니다"));

        OrderResponse response = OrderResponse.fromEntity(canceledOrder);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {

        Order order = orderServ.selectById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 주문 ID입니다."));

        OrderResponse response = OrderResponse.fromEntity(order);

        return ResponseEntity.ok(response);
    }

}

