package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Order;

import java.util.List;
import java.util.Optional;

public interface IF_OrderService {
    public Long createOrder(Long memberId, String content);

    public void cancelOrder(Long orderId);

    public List<Order> selectall();

    Optional<Order> selectById(Long createdOrderId);
}
