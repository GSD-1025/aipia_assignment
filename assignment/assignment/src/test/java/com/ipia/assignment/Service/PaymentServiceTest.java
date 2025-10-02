package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import com.ipia.assignment.Repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class PaymentServiceTest {
    @Autowired
    PaymentService paymentServ;
    @Autowired
    OrderRepository orderRepo;
    @Autowired
    PaymentRepository paymentRepo;
    @Autowired
    MemberRepository memberRepo;

    private Long setUpOrder(OrderStatus status) {
        Member member = new Member();
        member.setUserId("TestId");
        member.setName("테스트");
        member.setPassword("1234");
        member.setAddress(new Address("서울", "종로"));
        memberRepo.save(member);

        Order order = new Order();
        order.setMember(member);
        order.setContent("테스트 상품");
        order.setStatus(status);
        orderRepo.save(order);

        orderRepo.flush();

        return order.getId();
    }

    @Test
    void processPayment_SUCCESS() {
        Long orderId = setUpOrder(OrderStatus.WAITING);
        int price = 10000;
        PaymentMethod method = PaymentMethod.CARD;

        Long paymentId = paymentServ.processPayment(orderId, price, method);

        Payment savedPayment = paymentRepo.findById(paymentId).orElseThrow();
        assertThat(savedPayment.getPrice()).isEqualTo(price);
        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.COMPLETE);

        Order paidOrder = orderRepo.findById(orderId).orElseThrow();
        assertThat(paidOrder.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void processPayment_FAIL() {

        Long orderId = setUpOrder(OrderStatus.PAID);
        int price = 10000;
        PaymentMethod method = PaymentMethod.CARD;

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> paymentServ.processPayment(orderId, price, method),
                "처리 불가능한 주문 결제 시 예외가 발생합니다.");

        assertThat(e.getMessage()).contains("결제 처리가 불가능한 주문입니다.");
    }

}
