package com.example.splitwise.api.controller;

import com.example.splitwise.api.dto.CreateGroupRequest;
import com.example.splitwise.domain.entity.GroupEntity;
import com.example.splitwise.domain.repo.GroupRepository;
import com.example.splitwise.domain.service.SplitwiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final SplitwiseService splitwiseService;
    private final GroupRepository groupRepository;

    public GroupController(SplitwiseService splitwiseService, GroupRepository groupRepository) {
        this.splitwiseService = splitwiseService;
        this.groupRepository = groupRepository;
    }

    @PostMapping
    public GroupEntity create(@Valid @RequestBody CreateGroupRequest req) {
        return splitwiseService.createGroup(req.name());
    }

    @GetMapping
    public List<GroupEntity> list() {
        return groupRepository.findAll();
    }

    @GetMapping("/{groupId}")
    public GroupEntity get(@PathVariable Long groupId) {
        return splitwiseService.getGroupOrThrow(groupId);
    }
}
