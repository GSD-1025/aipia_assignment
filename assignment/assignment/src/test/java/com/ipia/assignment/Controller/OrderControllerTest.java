package com.ipia.assignment.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipia.assignment.DTO.OrderRequest;
import com.ipia.assignment.Entity.Address;
import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Entity.Order;
import com.ipia.assignment.Entity.OrderStatus;
import com.ipia.assignment.Exception.ResourceNotFoundException;
import com.ipia.assignment.Repository.MemberRepository;
import com.ipia.assignment.Repository.OrderRepository;
import com.ipia.assignment.Service.MemberServiceImpl;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class OrderControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MemberRepository memberRepo;
    @Autowired
    private MemberServiceImpl memberServ;
    @Autowired
    private OrderRepository orderRepo;

    private Long memberId;

    @BeforeEach
    void setUp() {
        Member member = Member.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .address(new Address("서울", "종로"))
                .build();
        memberServ.insert(member);

        this.memberId = memberServ.selectByUserId("TestId").get().getId();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    void createOrder_SUCCESS() throws Exception {
        String orderContent = "테스트 상품 주문";
        OrderRequest request = OrderRequest.builder()
                .memberId(memberId)
                .content(orderContent)
                .build();

        ResultActions actions = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)));


        actions.andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").isNumber())
                .andExpect(jsonPath("$.content").value(orderContent))
                .andExpect(jsonPath("$.status").value(OrderStatus.WAITING.name()));


        Long orderId = actions.andReturn().getResponse().getContentAsString().contains("orderId") ?
                objectMapper.readTree(actions.andReturn().getResponse().getContentAsString()).get("orderId").asLong() : null;
        assertThat(orderRepo.findById(orderId).get().getStatus()).isEqualTo(OrderStatus.WAITING);
    }

    @Test
    void cancelOrder_SUCCESS() throws Exception {
        Long orderCancelId = createOrder(memberId, "취소 대상 상품", OrderStatus.WAITING);

        ResultActions actions = mockMvc.perform(patch("/api/orders/{orderId}/cancel", orderCancelId)
                .contentType(MediaType.APPLICATION_JSON));

        actions
                .andExpect(status().isOk()) // 200 OK
                .andExpect(jsonPath("$.orderId").value(orderCancelId))
                .andExpect(jsonPath("$.status").value(OrderStatus.CANCEL.name()));

        assertThat(orderRepo.findById(orderCancelId).orElseThrow(() ->
                new ResourceNotFoundException("취소 주문 조회에 실패했습니다.")).getStatus()).isEqualTo(OrderStatus.CANCEL);
    }

    @Test
    void getOrder_SUCCESS() throws Exception {
        String orderContent = "테스트 상품";
        String orderMemberName = "테스트";
        Long orderId = createOrder(memberId, orderContent, OrderStatus.WAITING);

        ResultActions actions = mockMvc.perform(get("/api/orders/{orderId}", orderId)
                .contentType(MediaType.APPLICATION_JSON));

        actions.andExpect(status().isOk()) // 200 OK
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.content").value(orderContent))
                .andExpect(jsonPath("$.status").value(OrderStatus.WAITING.name()))
                .andExpect(jsonPath("$.memberId").value(memberId)) // 연관 회원 ID
                .andExpect(jsonPath("$.memberName").value(orderMemberName)); // 연관 회원 이름
    }

    private Long createOrder(Long memberId, String content, OrderStatus status) {
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("회원 조회에 실패했습니다."));
        Order order = Order.builder()
                .member(member)
                .content(content)
                .status(status)
                .build();
        orderRepo.save(order);
        return order.getId();
    }
}
