package com.ipia.assignment.Service;

import com.ipia.assignment.DTO.PaymentResponse;
import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Exception.ResourceNotFoundException;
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
        Member member = Member.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .address(new Address("서울", "종로"))
                .build();
        memberRepo.save(member);

        Order order = Order.builder()
                .member(member)
                .content("테스트 상품")
                .status(status)
                .build();
        orderRepo.save(order);
        orderRepo.flush();

        return order.getId();
    }

    @Test
    void processPayment_SUCCESS() {
        Long orderId = setUpOrder(OrderStatus.WAITING);
        int price = 10000;
        PaymentMethod method = PaymentMethod.CARD;

        PaymentResponse response = paymentServ.processPayment(orderId, price, method);
        Long paymentId = response.getPaymentId();

        Payment savedPayment = paymentRepo.findById(paymentId).orElseThrow(() -> new ResourceNotFoundException("결제 조회에 실패했습니다."));
        assertThat(savedPayment.getPrice()).isEqualTo(price);
        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.COMPLETE);

        Order paidOrder = orderRepo.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("주문 조회에 실패했습니다."));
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
