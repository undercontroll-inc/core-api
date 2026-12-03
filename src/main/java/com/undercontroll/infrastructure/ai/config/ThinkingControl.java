package com.undercontroll.infrastructure.ai.config;

import java.util.Set;

public enum ThinkingControl {
    NONE(Set.of()),
    BUDGET(Set.of(ThinkingPolicy.OFF, ThinkingPolicy.LOW, ThinkingPolicy.HIGH)),
    LEVEL(Set.of(ThinkingPolicy.MINIMAL, ThinkingPolicy.LOW, ThinkingPolicy.HIGH)),
    REASONING_EFFORT(Set.of(ThinkingPolicy.MINIMAL, ThinkingPolicy.LOW, ThinkingPolicy.HIGH)),
    UNKNOWN(Set.of());

    private final Set<ThinkingPolicy> supported;

    ThinkingControl(Set<ThinkingPolicy> supported) {
        this.supported = supported;
    }

    public boolean supports(ThinkingPolicy policy) {
        return supported.contains(policy);
    }
}
