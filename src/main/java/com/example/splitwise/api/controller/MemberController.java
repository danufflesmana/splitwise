package com.example.splitwise.api.controller;

import com.example.splitwise.api.dto.CreateMemberRequest;
import com.example.splitwise.domain.entity.MemberEntity;
import com.example.splitwise.domain.repo.MemberRepository;
import com.example.splitwise.domain.service.SplitwiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/members")
public class MemberController {

    private final SplitwiseService splitwiseService;
    private final MemberRepository memberRepository;

    public MemberController(SplitwiseService splitwiseService, MemberRepository memberRepository) {
        this.splitwiseService = splitwiseService;
        this.memberRepository = memberRepository;
    }

    @PostMapping
    public MemberEntity create(
            @PathVariable Long groupId,
            @Valid @RequestBody CreateMemberRequest req
    ) {
        return splitwiseService.createMember(groupId, req.name(), req.email());
    }

    @GetMapping
    public List<MemberEntity> list(@PathVariable Long groupId) {
        splitwiseService.getGroupOrThrow(groupId);
        return memberRepository.findByGroupId(groupId);
    }
}
