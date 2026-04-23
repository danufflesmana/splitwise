package com.example.splitwise.domain.service;

import com.example.splitwise.api.dto.CreateExpenseRequest;
import com.example.splitwise.api.error.BadRequestException;
import com.example.splitwise.api.error.NotFoundException;
import com.example.splitwise.domain.entity.*;
import com.example.splitwise.domain.repo.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class SplitwiseService {

    private final GroupRepository groupRepository;
    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;
    private final SplitRepository splitRepository;
    private final PaymentRepository paymentRepository;

    public SplitwiseService(
            GroupRepository groupRepository,
            MemberRepository memberRepository,
            ExpenseRepository expenseRepository,
            SplitRepository splitRepository,
            PaymentRepository paymentRepository
    ) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
        this.splitRepository = splitRepository;
        this.paymentRepository = paymentRepository;
    }

    public GroupEntity getGroupOrThrow(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));
    }

    public MemberEntity getMemberOrThrow(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Member not found: " + memberId));
    }

    @Transactional
    public GroupEntity createGroup(String name) {
        GroupEntity g = new GroupEntity();
        g.setName(name);
        return groupRepository.save(g);
    }

    @Transactional
    public MemberEntity createMember(Long groupId, String name, String email) {
        GroupEntity group = getGroupOrThrow(groupId);
        MemberEntity m = new MemberEntity();
        m.setGroup(group);
        m.setName(name);
        m.setEmail(email);
        return memberRepository.save(m);
    }

    @Transactional
    public ExpenseEntity createExpense(Long groupId, CreateExpenseRequest req) {
        GroupEntity group = getGroupOrThrow(groupId);
        MemberEntity paidBy = getMemberOrThrow(req.paidByMemberId());
        if (!paidBy.getGroup().getId().equals(groupId)) {
            throw new BadRequestException("paidByMemberId does not belong to group " + groupId);
        }
        if (req.splits() == null || req.splits().isEmpty()) {
            throw new BadRequestException("splits must not be empty");
        }

        BigDecimal sum = req.splits().stream()
                .map(CreateExpenseRequest.SplitItem::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (sum.compareTo(req.amount()) != 0) {
            throw new BadRequestException("sum(splits) must equal amount");
        }

        ExpenseEntity e = new ExpenseEntity();
        e.setGroup(group);
        e.setDescription(req.description());
        e.setAmount(req.amount());
        e.setCurrency(req.currency() == null || req.currency().isBlank() ? "USD" : req.currency());
        e.setPaidBy(paidBy);
        e = expenseRepository.save(e);

        for (CreateExpenseRequest.SplitItem s : req.splits()) {
            MemberEntity member = getMemberOrThrow(s.memberId());
            if (!member.getGroup().getId().equals(groupId)) {
                throw new BadRequestException("split memberId does not belong to group " + groupId);
            }
            SplitEntity split = new SplitEntity();
            split.setExpense(e);
            split.setMember(member);
            split.setAmount(s.amount());
            splitRepository.save(split);
        }

        return e;
    }

    @Transactional
    public PaymentEntity createPayment(Long groupId, Long fromMemberId, Long toMemberId, BigDecimal amount) {
        if (fromMemberId.equals(toMemberId)) {
            throw new BadRequestException("fromMemberId and toMemberId must be different");
        }
        GroupEntity group = getGroupOrThrow(groupId);
        MemberEntity from = getMemberOrThrow(fromMemberId);
        MemberEntity to = getMemberOrThrow(toMemberId);
        if (!from.getGroup().getId().equals(groupId) || !to.getGroup().getId().equals(groupId)) {
            throw new BadRequestException("Members must belong to group " + groupId);
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("amount must be > 0");
        }

        PaymentEntity p = new PaymentEntity();
        p.setGroup(group);
        p.setFrom(from);
        p.setTo(to);
        p.setAmount(amount);
        return paymentRepository.save(p);
    }

    public Map<Long, BigDecimal> computeNetBalances(Long groupId) {
        getGroupOrThrow(groupId);

        List<MemberEntity> members = memberRepository.findByGroupId(groupId);
        Map<Long, BigDecimal> net = new LinkedHashMap<>();
        for (MemberEntity m : members) {
            net.put(m.getId(), BigDecimal.ZERO);
        }

        List<ExpenseEntity> expenses = expenseRepository.findByGroupId(groupId);
        for (ExpenseEntity e : expenses) {
            Long payerId = e.getPaidBy().getId();
            net.put(payerId, net.getOrDefault(payerId, BigDecimal.ZERO).add(e.getAmount()));

            List<SplitEntity> splits = splitRepository.findByExpenseId(e.getId());
            for (SplitEntity s : splits) {
                Long memberId = s.getMember().getId();
                net.put(memberId, net.getOrDefault(memberId, BigDecimal.ZERO).subtract(s.getAmount()));
            }
        }

        List<PaymentEntity> payments = paymentRepository.findByGroupId(groupId);
        for (PaymentEntity p : payments) {
            net.put(p.getFrom().getId(), net.getOrDefault(p.getFrom().getId(), BigDecimal.ZERO).add(p.getAmount()));
            net.put(p.getTo().getId(), net.getOrDefault(p.getTo().getId(), BigDecimal.ZERO).subtract(p.getAmount()));
        }

        return net;
    }

    public List<Settlement> simplifyDebts(Long groupId) {
        Map<Long, BigDecimal> net = computeNetBalances(groupId);

        record Entry(Long memberId, BigDecimal amount) {}

        ArrayDeque<Entry> creditors = new ArrayDeque<>();
        ArrayDeque<Entry> debtors = new ArrayDeque<>();

        for (var e : net.entrySet()) {
            BigDecimal amt = e.getValue().setScale(4, RoundingMode.HALF_UP);
            if (amt.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Entry(e.getKey(), amt));
            } else if (amt.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new Entry(e.getKey(), amt.abs()));
            }
        }

        List<Settlement> settlements = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Entry c = creditors.removeFirst();
            Entry d = debtors.removeFirst();

            BigDecimal pay = c.amount().min(d.amount());
            settlements.add(new Settlement(d.memberId(), c.memberId(), pay));

            BigDecimal cLeft = c.amount().subtract(pay);
            BigDecimal dLeft = d.amount().subtract(pay);

            if (cLeft.compareTo(BigDecimal.ZERO) > 0) {
                creditors.addFirst(new Entry(c.memberId(), cLeft));
            }
            if (dLeft.compareTo(BigDecimal.ZERO) > 0) {
                debtors.addFirst(new Entry(d.memberId(), dLeft));
            }
        }

        return settlements;
    }

    public record Settlement(Long fromMemberId, Long toMemberId, BigDecimal amount) {
    }
}
