package com.ipia.assignment.Service;

import com.ipia.assignment.DTO.OrderResponse;
import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Entity.Order;
import com.ipia.assignment.Entity.OrderStatus;
import com.ipia.assignment.Exception.InvalidOrderStatusException;
import com.ipia.assignment.Exception.ResourceNotFoundException;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepo;
    private final MemberRepository memberRepo;

    @Transactional
    public OrderResponse createOrder(Long memberId, String content){
        Member member = memberRepo.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 회원입니다."));
        Order order = Order.builder()
                .member(member)
                .content(content)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.WAITING)
                .build();
        orderRepo.save(order);
        return OrderResponse.fromEntity(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 주문입니다."));
        if(order.getStatus() == OrderStatus.PAID) {
            throw new InvalidOrderStatusException("지불이 완료된 주문은 취소할 수 없습니다.");
        }
        order.cancel();
    }


    public Optional<Order> selectById(Long orderId) {
        return orderRepo.findById(orderId);
    }
}
