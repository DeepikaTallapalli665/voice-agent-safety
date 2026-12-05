package com.yubi.voicesafety.rules;

public interface SafetyRule {

    String check(String transcript);
}