package com.example.splitwise.domain.repo;

import com.example.splitwise.domain.entity.SplitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SplitRepository extends JpaRepository<SplitEntity, Long> {
    List<SplitEntity> findByExpenseId(Long expenseId);
}
