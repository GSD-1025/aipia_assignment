package com.ipia.assignment.DTO;

import com.ipia.assignment.Entity.Address;
import com.ipia.assignment.Entity.Member;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class MemberRequest {

    @NotBlank(message = "아이디는 필수 입력 값입니다.")
    @Size(min = 4, max = 20, message = "아이디는 4자에서 20자 사이여야 합니다.")
    private String userId;

    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    private String password;

    @NotBlank(message = "이름은 필수 입력 값입니다.")
    private String name;

    private String city;

    private String street;


    public Member toEntity() {
        return Member.builder()
                .userId(this.userId)
                .password(this.password)
                .name(this.name)
                .address(new Address(this.city, this.street)) // Address가 값 객체인 경우
                .build();
    }
}
