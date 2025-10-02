package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class OrderServiceTest {
    @Autowired
    OrderService orderServ;
    @Autowired
    OrderRepository orderRepo;
    @Autowired
    MemberRepository memberRepo;

    private Long memberId;

    @BeforeEach
    void setUp() {
        Member member = new Member();
        member.setUserId("TestId");
        member.setName("테스트");
        member.setPassword("1234");
        member.setAddress(new Address("서울", "종로"));
        memberRepo.save(member);
        memberId = member.getId();
    }

    @Test
    void createOrder_SUCCESS() {
        String content = "상품 A";

        Long orderId = orderServ.createOrder(memberId, content);

        Order savedOrder = orderRepo.findById(orderId).orElseThrow();

        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getContent()).isEqualTo(content);
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.WAITING);
    }

    @Test
    void cancelOrder_SUCCESS() {
        Long orderId = orderServ.createOrder(memberId, "주문 취소 상품");

        orderServ.cancelOrder(orderId);
        Order cancelledOrder = orderRepo.findById(orderId).orElseThrow();

        assertThat(cancelledOrder.getStatus()).isEqualTo(OrderStatus.CANCEL);
    }

    @Test
    void cancelOrder_FAIL() {
        Order order = new Order();
        order.setMember(memberRepo.findById(memberId).orElseThrow());
        order.setContent("주문 완료 상품");
        order.setStatus(OrderStatus.COMPLETE);
        orderRepo.save(order);
        Long orderId = order.getId();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> orderServ.cancelOrder(orderId),
                "완료된 주문 취소 시 예외가 발생합니다.");

        assertThat(e.getMessage()).contains("완료된 주문은 취소할 수 없습니다.");
    }


}
