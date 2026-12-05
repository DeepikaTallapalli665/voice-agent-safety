package com.yubi.voicesafety.rules;

public class UnauthorizedGuaranteeRule implements SafetyRule {

    @Override
    public String check(String transcript) {

        String text = transcript.toLowerCase();

        if (text.contains("guarantee your loan approval")
                || text.contains("your loan is definitely approved")
                || text.contains("guaranteed loan approval")
                || text.contains("approval is guaranteed")) {

            return "UNAUTHORIZED_FINANCIAL_GUARANTEE";
        }

        return null;
    }
}