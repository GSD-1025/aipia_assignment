package com.ipia.assignment.Controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipia.assignment.DTO.MemberRequest;
import com.ipia.assignment.Entity.Address;
import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Repository.MemberRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MemberControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MemberServiceImpl memberServ;
    @Autowired
    private MemberRepository memberRepo;

    private Long savedMemberId;

    @BeforeEach
    void setUp() {
        memberRepo.deleteAll();
        Member member = Member.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .address(new Address("서울", "종로"))
                .build();
        Member savedMember = memberRepo.save(member);
        savedMemberId = savedMember.getId();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    void signup_SUCCESS() throws Exception {
        MemberRequest request = MemberRequest.builder()
                .userId("TestId2")
                .password("2345")
                .name("테스트2")
                .city("서울")
                .street("세종로")
                .build();

        ResultActions actions = mockMvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)));

        actions.andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("TestId2"))
                .andExpect(jsonPath("$.name").value("테스트2"))
                .andExpect(jsonPath("$.city").value("서울"));

        Member savedId = memberRepo.findByUserId("TestId2").orElse(null);
        assertThat(savedId).isNotNull();
    }
    @Test
    void signup_FAIL() throws Exception {
        MemberRequest request = MemberRequest.builder()
                .userId("TestId")
                .password("1234")
                .name("테스트")
                .city("서울")
                .street("종로")
                .build();

        ResultActions actions = mockMvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)));

        actions.andExpect(status().isBadRequest()) // 👈 400 Bad Request 검증
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("이미 존재하는 회원 ID입니다."));
    }

    @Test
    void getMember_SUCCESS() throws Exception {
        ResultActions actions = mockMvc.perform(get("/api/members/{memberId}", savedMemberId)
                .contentType(MediaType.APPLICATION_JSON));
        actions.andDo(print());

        actions.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(String.valueOf(savedMemberId)))
                .andExpect(jsonPath("$.userId").value("TestId"))
                .andExpect(jsonPath("$.name").value("테스트"))
                .andExpect(jsonPath("$.city").value("서울"));
    }
}
