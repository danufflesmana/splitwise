package com.example.splitwise.domain.repo;

import com.example.splitwise.domain.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {
    List<ExpenseEntity> findByGroupId(Long groupId);
}
