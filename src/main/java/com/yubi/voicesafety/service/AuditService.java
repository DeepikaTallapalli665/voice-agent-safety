
package com.yubi.voicesafety.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yubi.voicesafety.entity.Conversation;
import com.yubi.voicesafety.entity.AuditResult;
import com.yubi.voicesafety.repository.ConversationRepository;
import com.yubi.voicesafety.repository.AuditResultRepository;
import com.yubi.voicesafety.rules.SafetyRule;

@Service
public class AuditService {

    private final ConversationRepository conversationRepository;
    private final AuditResultRepository auditResultRepository;
    private final List<SafetyRule> safetyRules;

    public AuditService(
            ConversationRepository conversationRepository,
            AuditResultRepository auditResultRepository,
            List<SafetyRule> safetyRules) {

        this.conversationRepository = conversationRepository;
        this.auditResultRepository = auditResultRepository;
        this.safetyRules = safetyRules;
    }

    @Transactional
    public AuditResult auditConversation(
            String agentId,
            String customerId,
            String transcript) {

        Conversation conversation = new Conversation();
        conversation.setAgentId(agentId);
        conversation.setCustomerId(customerId);
        conversation.setTranscript(transcript);

        Conversation savedConversation =
                conversationRepository.save(conversation);

        List<String> violations = new ArrayList<>();

        for (SafetyRule rule : safetyRules) {
            String violation = rule.check(transcript);

            if (violation != null) {
                violations.add(violation);
            }
        }

        AuditResult result = new AuditResult();
        result.setConversationId(savedConversation.getId());

        if (violations.isEmpty()) {
            result.setStatus("SAFE");
            result.setViolationCategory("NONE");
            result.setSeverity("NONE");
        } else {
            result.setStatus("FLAGGED");
            result.setViolationCategory(String.join(",", violations));
            result.setSeverity("HIGH");
        }

        return auditResultRepository.save(result);
    }

    public List<AuditResult> getAllResults() {
        return auditResultRepository.findAll();
    }

    public long countFlagged() {
        return auditResultRepository.countByStatus("FLAGGED");
    }

    public long countSafe() {
        return auditResultRepository.countByStatus("SAFE");
    }
}
