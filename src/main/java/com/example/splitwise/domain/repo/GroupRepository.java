package com.example.splitwise.domain.repo;

import com.example.splitwise.domain.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<GroupEntity, Long> {
}
