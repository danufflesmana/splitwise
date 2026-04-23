package com.example.splitwise.api.controller;

import com.example.splitwise.api.dto.CreatePaymentRequest;
import com.example.splitwise.domain.entity.PaymentEntity;
import com.example.splitwise.domain.repo.PaymentRepository;
import com.example.splitwise.domain.service.SplitwiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/payments")
public class PaymentController {

    private final SplitwiseService splitwiseService;
    private final PaymentRepository paymentRepository;

    public PaymentController(SplitwiseService splitwiseService, PaymentRepository paymentRepository) {
        this.splitwiseService = splitwiseService;
        this.paymentRepository = paymentRepository;
    }

    @PostMapping
    public PaymentEntity create(
            @PathVariable Long groupId,
            @Valid @RequestBody CreatePaymentRequest req
    ) {
        return splitwiseService.createPayment(groupId, req.fromMemberId(), req.toMemberId(), req.amount());
    }

    @GetMapping
    public List<PaymentEntity> list(@PathVariable Long groupId) {
        splitwiseService.getGroupOrThrow(groupId);
        return paymentRepository.findByGroupId(groupId);
    }
}
