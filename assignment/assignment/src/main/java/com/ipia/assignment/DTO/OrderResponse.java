package com.ipia.assignment.DTO;

import com.ipia.assignment.Entity.Order;
import com.ipia.assignment.Entity.OrderStatus;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderResponse {
    private final Long orderId;
    private final String content;
    private final OrderStatus status;
    private final LocalDateTime orderDate;
    private final Long memberId;
    private final String memberName;

    private OrderResponse(Long orderId, String content, OrderStatus status, LocalDateTime orderDate, Long memberId, String memberName) {
        this.orderId = orderId;
        this.content = content;
        this.status = status;
        this.orderDate = orderDate;
        this.memberId = memberId;
        this.memberName = memberName;
    }

    public static OrderResponse fromEntity(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getContent(),
                order.getStatus(),
                order.getOrderDate(),
                order.getMember().getId(),
                order.getMember().getName()
        );
    }
}
