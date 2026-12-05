package com.yubi.voicesafety.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.yubi.voicesafety.entity.AuditResult;

public interface AuditResultRepository extends JpaRepository<AuditResult, Long> {

    List<AuditResult> findByConversationId(Long conversationId);

    long countByStatus(String status);
}