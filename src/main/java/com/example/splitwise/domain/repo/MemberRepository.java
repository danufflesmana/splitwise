package com.example.splitwise.domain.repo;

import com.example.splitwise.domain.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {
    List<MemberEntity> findByGroupId(Long groupId);
}
