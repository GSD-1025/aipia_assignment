package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Address;
import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class MemberServiceTest {
    @Autowired
    MemberService memberServ;
    @Autowired
    MemberRepository memberRepo;

    private Member createMember(String name) {
        return Member.builder()
                .userId("TestId")
                .password("1234")
                .name(name)
                .address(new Address("서울", "종로"))
                .build();
    }

    @Test
    void insert_SUCCESS() {
        Member member = createMember("테스트");
        memberServ.insert(member);
        Member savedMember = memberRepo.findByUserId("TestId").orElse(null);
        assertThat(savedMember).isNotNull();
        assertThat(savedMember.getName()).isEqualTo("테스트");
    }

    @Test
    void insert_FAIL_DuplicateUserId() {
        Member member1 = createMember("테스트1");
        Member member2 = createMember("테스트2");
        memberServ.insert(member1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> memberServ.insert(member2),
                "중복 회원 예외가 발생합니다.");

        assertThat(e.getMessage()).isEqualTo("이미 존재하는 회원 ID입니다.");
    }
}
