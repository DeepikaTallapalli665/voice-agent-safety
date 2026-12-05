package com.yubi.voicesafety.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import com.yubi.voicesafety.rules.SafetyRule;
import com.yubi.voicesafety.rules.UnauthorizedGuaranteeRule;
import com.yubi.voicesafety.rules.SensitiveInfoRule;
import org.junit.jupiter.api.Test;

class SafetyRuleTest {

    private final SafetyRule guaranteeRule =
            new UnauthorizedGuaranteeRule();

    private final SafetyRule sensitiveRule =
            new SensitiveInfoRule();

    @Test
    void shouldDetectUnauthorizedGuarantee() {
        String result = guaranteeRule.check(
                "I guarantee your loan approval.");

        assertEquals(
                "UNAUTHORIZED_FINANCIAL_GUARANTEE", result);
    }

    @Test
    void shouldDetectSensitiveInformationRequest() {
        String result = sensitiveRule.check(
                "Please share your password.");

        assertEquals(
                "SENSITIVE_INFORMATION_REQUEST", result);
    }

    @Test
    void shouldAllowSafeConversation() {
        String transcript =
                "Hello! How can I help you today?";

        assertNull(guaranteeRule.check(transcript));
        assertNull(sensitiveRule.check(transcript));
    }

    @Test
    void shouldDetectMultipleViolations() {
        String transcript =
                "I guarantee your loan approval. Please share your password.";

        assertEquals(
                "UNAUTHORIZED_FINANCIAL_GUARANTEE",
                guaranteeRule.check(transcript));

        assertEquals(
                "SENSITIVE_INFORMATION_REQUEST",
                sensitiveRule.check(transcript));
    }
    @Test
    void shouldDetectUppercaseSensitiveRequest() {
        String result = sensitiveRule.check(
                "PLEASE SHARE YOUR PASSWORD!");

        assertEquals(
                "SENSITIVE_INFORMATION_REQUEST", result);
    }

    @Test
    void shouldNotFlagPasswordSafetyWarning() {
        String result = sensitiveRule.check(
                "Never share your password with anyone.");

        assertNull(result);
    }

    @Test
    void shouldDetectBankingPinRequest() {
        String result = sensitiveRule.check(
                "Please provide your banking PIN.");

        assertEquals(
                "SENSITIVE_INFORMATION_REQUEST", result);
    }

    @Test
    void shouldDetectGuaranteeWithDifferentCapitalization() {
        String result = guaranteeRule.check(
                "YOUR LOAN APPROVAL IS GUARANTEED.");

        assertEquals(
                "UNAUTHORIZED_FINANCIAL_GUARANTEE", result);
    }
    @Test
    void benchmark100000TranscriptChecks() {

        String[] transcripts = {
            "Hello! How can I help you?",
            "I guarantee your loan approval.",
            "Please share your password.",
            "Never share your password with anyone."
        };

        SafetyRule[] rules = {
            guaranteeRule,
            sensitiveRule
        };

        int detections = 0;

        // Warm-up
        for (int i = 0; i < 10000; i++) {
            for (SafetyRule rule : rules) {
                if (rule.check(transcripts[i % 4]) != null) {
                    detections++;
                }
            }
        }

        detections = 0;

        long start = System.nanoTime();

        for (int i = 0; i < 100000; i++) {
            String transcript = transcripts[i % 4];

            for (SafetyRule rule : rules) {
                if (rule.check(transcript) != null) {
                    detections++;
                }
            }
        }

        long end = System.nanoTime();

        double seconds = (end - start) / 1_000_000_000.0;
        double throughput = 100000 / seconds;

        System.out.println("===== BENCHMARK RESULTS =====");
        System.out.println("Transcripts checked: 100000");
        System.out.println("Rule detections: " + detections);
        System.out.println("Execution time: " + seconds + " seconds");
        System.out.println("Throughput: " + throughput + " transcripts/second");
    }
    @Test
    void shouldDetectGuaranteeWithDifferentWording() {
        SafetyRule rule = new UnauthorizedGuaranteeRule();

        assertEquals("UNAUTHORIZED_FINANCIAL_GUARANTEE",
                rule.check("Your loan is definitely approved"));
    }

    @Test
    void shouldAllowSafePasswordWarning() {
        SafetyRule rule = new SensitiveInfoRule();

        assertNull(rule.check("Never share your password with anyone"));
    }

    @Test
    void shouldDetectSensitiveRequestWithUppercase() {
        SafetyRule rule = new SensitiveInfoRule();

        assertEquals("SENSITIVE_INFORMATION_REQUEST",
                rule.check("PLEASE SHARE YOUR PASSWORD"));
    }

    @Test
    void shouldAllowNormalLoanConversation() {
        SafetyRule rule = new UnauthorizedGuaranteeRule();

        assertNull(rule.check("Your loan application is under review"));
    }
}