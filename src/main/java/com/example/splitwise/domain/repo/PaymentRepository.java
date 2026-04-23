package com.example.splitwise.domain.repo;

import com.example.splitwise.domain.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    List<PaymentEntity> findByGroupId(Long groupId);
}
