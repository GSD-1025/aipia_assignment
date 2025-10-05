package com.ipia.assignment.Service;

import com.ipia.assignment.DTO.OrderResponse;
import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Exception.ResourceNotFoundException;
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
        Member member = Member.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .address(new Address("서울", "종로"))
                .build();
        memberRepo.save(member);
        memberId = member.getId();
    }

    @Test
    void createOrder_SUCCESS() {
        String content = "상품 A";

        OrderResponse response = orderServ.createOrder(memberId, content);
        Long orderId = response.getOrderId();

        Order savedOrder = orderRepo.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("주문 조회를 실패했습니다."));

        assertThat(savedOrder).isNotNull();
        assertThat(savedOrder.getContent()).isEqualTo(content);
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.WAITING);
    }

    @Test
    void cancelOrder_SUCCESS() {
        OrderResponse response = orderServ.createOrder(memberId, "주문 취소 상품");
        Long orderId = response.getOrderId();

        orderServ.cancelOrder(orderId);
        Order cancelledOrder = orderRepo.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("취소 주문 조회를 실패했습니다."));

        assertThat(cancelledOrder.getStatus()).isEqualTo(OrderStatus.CANCEL);
    }

    @Test
    void cancelOrder_FAIL() {
        Order order = Order.builder()
                .member(memberRepo.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("회원 조회에 실패했습니다.")))
                .content("주문 완료 상품")
                .status(OrderStatus.PAID)
                .build();
        orderRepo.save(order);
        Long orderId = order.getId();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> orderServ.cancelOrder(orderId),
                "완료된 주문 취소 시 예외가 발생합니다.");

        assertThat(e.getMessage()).contains("지불이 완료된 주문은 취소할 수 없습니다.");
    }


}
