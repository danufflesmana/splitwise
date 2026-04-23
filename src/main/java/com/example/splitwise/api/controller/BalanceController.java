package com.example.splitwise.api.controller;

import com.example.splitwise.domain.service.SplitwiseService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups/{groupId}")
public class BalanceController {

    private final SplitwiseService splitwiseService;

    public BalanceController(SplitwiseService splitwiseService) {
        this.splitwiseService = splitwiseService;
    }

    @GetMapping("/balances")
    public Map<Long, BigDecimal> netBalances(@PathVariable Long groupId) {
        return splitwiseService.computeNetBalances(groupId);
    }

    @GetMapping("/settlements")
    public List<SplitwiseService.Settlement> settlements(@PathVariable Long groupId) {
        return splitwiseService.simplifyDebts(groupId);
    }
}
