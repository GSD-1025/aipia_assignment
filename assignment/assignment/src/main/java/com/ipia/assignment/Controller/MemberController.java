package com.ipia.assignment.Controller;


import com.ipia.assignment.Exception.ResourceNotFoundException;
import com.ipia.assignment.Service.MemberService;
import com.ipia.assignment.Entity.Member;
import com.ipia.assignment.DTO.MemberRequest; // 👈 DTO import
import com.ipia.assignment.DTO.MemberResponse;     // 👈 DTO import
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberServ;

    @PostMapping
    public ResponseEntity<MemberResponse> signup(@RequestBody @Valid MemberRequest signnup){

        Member member = signnup.toEntity();
        memberServ.insert(member);

        Member savedMember = memberServ.selectByUserId(member.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("회원 저장 후 조회에 실패했습니다."));

        MemberResponse response = MemberResponse.fromEntity(savedMember);
        return ResponseEntity
                .created(URI.create("/api/members/" + savedMember.getId()))
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<MemberResponse>> userlist() {

        List<Member> members = memberServ.selectall();

        List<MemberResponse> responseList = members.stream()
                .map(MemberResponse::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<MemberResponse> getMember(@PathVariable Long memberId) {
        Member member = memberServ.selectById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("존재하지 않는 회원 ID입니다."));
        MemberResponse response = MemberResponse.fromEntity(member);

        return ResponseEntity.ok(response);
    }


}
