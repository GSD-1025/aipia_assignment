package com.ipia.assignment.Service;

import com.ipia.assignment.DTO.OrderResponse;
import com.ipia.assignment.Entity.Order;

import java.util.Optional;

public interface OrderService {
    public OrderResponse createOrder(Long memberId, String content);

    public void cancelOrder(Long orderId);


    Optional<Order> selectById(Long createdOrderId);
}
