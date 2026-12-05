
package com.yubi.voicesafety.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.yubi.voicesafety.dto.AuditRequest;
import com.yubi.voicesafety.entity.AuditResult;
import com.yubi.voicesafety.service.AuditService;

@RestController
@RequestMapping("/api/audits")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostMapping
    public AuditResult auditConversation(
            @Valid @RequestBody AuditRequest request) {

        return auditService.auditConversation(
                request.getAgentId(),
                request.getCustomerId(),
                request.getTranscript()
        );
    }

    @GetMapping
    public List<AuditResult> getAllResults() {
        return auditService.getAllResults();
    }

    @GetMapping("/summary")
    public String getSummary() {
        return "Safe: " + auditService.countSafe()
                + ", Flagged: " + auditService.countFlagged();
    }
}
