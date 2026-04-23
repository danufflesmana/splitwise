package com.example.splitwise.api.controller;

import com.example.splitwise.api.dto.CreateExpenseRequest;
import com.example.splitwise.domain.entity.ExpenseEntity;
import com.example.splitwise.domain.repo.ExpenseRepository;
import com.example.splitwise.domain.service.SplitwiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
public class ExpenseController {

    private final SplitwiseService splitwiseService;
    private final ExpenseRepository expenseRepository;

    public ExpenseController(SplitwiseService splitwiseService, ExpenseRepository expenseRepository) {
        this.splitwiseService = splitwiseService;
        this.expenseRepository = expenseRepository;
    }

    @PostMapping
    public ExpenseEntity create(
            @PathVariable Long groupId,
            @Valid @RequestBody CreateExpenseRequest req
    ) {
        return splitwiseService.createExpense(groupId, req);
    }

    @GetMapping
    public List<ExpenseEntity> list(@PathVariable Long groupId) {
        splitwiseService.getGroupOrThrow(groupId);
        return expenseRepository.findByGroupId(groupId);
    }
}
