package com.ipia.assignment.Service;

import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.Exception.DuplicateMemberException;
import com.ipia.assignment.Repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepo;

    @Transactional
    public void insert(Member member){
        validateDuplicateMember(member);
        memberRepo.save(member);
    }

    public List<Member> selectall(){
        return memberRepo.findAll();
    }

    public Optional<Member> selectById(Long id) {
        return memberRepo.findById(id);
    }

    public Optional<Member> selectByUserId(String userId) {
        return memberRepo.findByUserId(userId);
    }

    private void validateDuplicateMember(Member member){
        memberRepo.findByUserId(member.getUserId())
                .ifPresent(member1 -> {
                    throw new DuplicateMemberException("이미 존재하는 회원 ID입니다.");
                });
    }
}
