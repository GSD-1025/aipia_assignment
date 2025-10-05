package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Member;

import java.util.List;
import java.util.Optional;

public interface MemberService {
    public void insert(Member member);

    public List<Member> selectall();

    public Optional<Member> selectById(Long id);

    public Optional<Member> selectByUserId(String userId) ;
}
