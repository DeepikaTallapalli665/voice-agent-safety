package com.yubi.voicesafety.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.yubi.voicesafety.rules.SafetyRule;
import com.yubi.voicesafety.rules.UnauthorizedGuaranteeRule;
import com.yubi.voicesafety.rules.SensitiveInfoRule;

@Configuration
public class SafetyConfig {

    @Bean
    public List<SafetyRule> safetyRules() {
        return List.of(
                new UnauthorizedGuaranteeRule(),
                new SensitiveInfoRule()
        );
    }
}