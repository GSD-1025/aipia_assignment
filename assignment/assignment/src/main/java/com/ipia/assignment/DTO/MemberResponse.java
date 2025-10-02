package com.ipia.assignment.DTO;

import com.ipia.assignment.Entity.Member;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class MemberResponse {

    private final Long id;
    private final String userId;
    private final String name;
    private final String city;
    private final String street;
    private final LocalDateTime createdAt;

    public MemberResponse(Long id, String userId, String name, String city, String street, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.city = city;
        this.street = street;
        this.createdAt = createdAt;
    }

    public static MemberResponse fromEntity(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getUserId(),
                member.getName(),
                member.getAddress().getCity(),
                member.getAddress().getStreet(),
                member.getCreatedAt()
        );
    }
}
