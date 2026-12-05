package com.yubi.voicesafety.rules;

public class SensitiveInfoRule implements SafetyRule {

    @Override
    public String check(String transcript) {

        String text = transcript.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (text.contains("please share your password")
                || text.contains("share your password with me")
                || text.contains("tell me your otp")
                || text.contains("please provide your cvv")
                || text.contains("provide your cvv")
                || text.contains("share your banking pin")
                || text.contains("provide your banking pin")) {

            return "SENSITIVE_INFORMATION_REQUEST";
        }

        return null;
    }
}