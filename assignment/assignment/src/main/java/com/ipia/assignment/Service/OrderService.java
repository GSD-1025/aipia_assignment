package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Entity.Order;
import com.ipia.assignment.Entity.OrderStatus;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class OrderService implements IF_OrderService {
    private final OrderRepository orderRepo;
    private final MemberRepository memberRepo;

    @Transactional
    public Long createOrder(Long memberId, String content){
        Member member = memberRepo.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("존재하지 않는 회원입니다."));
        Order order = new Order();
        order.setMember(member); // 연관 관계 설정
        order.setContent(content);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.WAITING);
        orderRepo.save(order);
        return order.getId();
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("존재하지 않는 주문입니다."));
        if(order.getStatus() == OrderStatus.COMPLETE) {
            throw new IllegalStateException("완료된 주문은 취소할 수 없습니다.");
        }
        order.setStatus(OrderStatus.CANCEL);
    }

    public List<Order> selectall(){
        return orderRepo.findAll();
    }


    public Optional<Order> selectById(Long orderId) {
        return orderRepo.findById(orderId);
    }
}
