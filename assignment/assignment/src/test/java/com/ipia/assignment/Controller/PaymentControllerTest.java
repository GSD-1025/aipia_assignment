package com.ipia.assignment.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipia.assignment.DTO.PaymentRequest;
import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import com.ipia.assignment.Repository.PaymentRepository;
import com.ipia.assignment.Service.MemberService;
import com.ipia.assignment.Service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PaymentControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MemberRepository memberRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private PaymentRepository paymentRepo;
    @Autowired
    private MemberService memberServ;
    @Autowired
    private PaymentService paymentServ;

    private Long setUpOrder(OrderStatus status, String userId) {
        Member member = new Member();
        member.setUserId(userId);
        member.setName("테스트");
        member.setPassword("1234");
        member.setAddress(new Address("서울", "종로"));
        memberServ.insert(member);

        Order order = new Order();
        Member savedMember = memberRepo.findByUserId(userId).orElseThrow();
        order.setMember(savedMember);
        order.setContent("테스트 상품");
        order.setStatus(status);
        orderRepo.save(order);

        return order.getId();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    void processPayment_SUCCESS() throws Exception {
        Long orderId = setUpOrder(OrderStatus.WAITING, "TestId");
        int price = 10000;

        PaymentRequest request = PaymentRequest.builder()
                .orderId(orderId)
                .price(price)
                .method(PaymentMethod.CARD)
                .build();

        ResultActions actions = mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)));


        actions.andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.price").value(price))
                .andExpect(jsonPath("$.status").value(PaymentStatus.COMPLETE.name()));


        Order paidOrder = orderRepo.findById(orderId).orElseThrow();
        assertThat(paidOrder.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void processPayment_FAIL() throws Exception {
        Long orderId = setUpOrder(OrderStatus.PAID, "TestId");
        int price = 10000;

        PaymentRequest request = PaymentRequest.builder()
                .orderId(orderId)
                .price(price)
                .method(PaymentMethod.CASH)
                .build();

        ResultActions actions = mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)));


        actions.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("결제 처리가 불가능한 주문입니다. (상태: PAID)"));
    }


    @Test
    void getPayment_SUCCESS() throws Exception {
        Long orderId = setUpOrder(OrderStatus.WAITING, "TestId");
        int price = 10000;
        PaymentMethod method = PaymentMethod.CARD;

        Long paymentId = paymentServ.processPayment(orderId, price, method);

        ResultActions actions = mockMvc.perform(get("/api/payments/{paymentId}", paymentId)
                .contentType(MediaType.APPLICATION_JSON));

        actions.andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(paymentId))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.price").value(price))
                .andExpect(jsonPath("$.method").value(method.name()))
                .andExpect(jsonPath("$.status").value(PaymentStatus.COMPLETE.name()));
    }

}
