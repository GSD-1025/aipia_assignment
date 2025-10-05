package com.ipia.assignment.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipia.assignment.DTO.PaymentRequest;
import com.ipia.assignment.DTO.PaymentResponse;
import com.ipia.assignment.Entity.*;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import com.ipia.assignment.Repository.PaymentRepository;
import com.ipia.assignment.Service.MemberServiceImpl;
import com.ipia.assignment.Service.PaymentServiceImpl;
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
    private MemberServiceImpl memberServ;
    @Autowired
    private PaymentServiceImpl paymentServ;

    private Long setUpOrder(OrderStatus status) {
        Member member = Member.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .address(new Address("서울", "종로"))
                .build();
        memberServ.insert(member);

        Order order = Order.builder()
                .member(member)
                .content("테스트 상품")
                .status(status)
                .build();
        orderRepo.save(order);

        return order.getId();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    void processPayment_SUCCESS() throws Exception {
        Long orderId = setUpOrder(OrderStatus.WAITING);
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
        Long orderId = setUpOrder(OrderStatus.PAID);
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
        Long orderId = setUpOrder(OrderStatus.WAITING);
        int price = 10000;
        PaymentMethod method = PaymentMethod.CARD;

        PaymentResponse response = paymentServ.processPayment(orderId, price, method);
        Long paymentId = response.getPaymentId();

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
