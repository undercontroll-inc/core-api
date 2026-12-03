package com.undercontroll.infrastructure.ai.config;

import java.util.Locale;

public record ModelCapabilities(ThinkingControl thinkingControl, boolean dedicatedTranscription) {

    public static ModelCapabilities of(AiProvider provider, String model) {
        String name = model == null ? "" : model.trim().toLowerCase(Locale.ROOT);
        return switch (provider) {
            case NONE -> new ModelCapabilities(ThinkingControl.NONE, false);
            case OPENAI -> new ModelCapabilities(openAiControl(name), false);
            case GEMINI -> gemini(name);
        };
    }

    private static ThinkingControl openAiControl(String model) {
        if (model.startsWith("gpt-5") || model.matches("o[1-9].*")) {
            return ThinkingControl.REASONING_EFFORT;
        }
        return ThinkingControl.NONE;
    }

    private static ModelCapabilities gemini(String model) {
        if (model.contains("transcribe")) {
            return new ModelCapabilities(ThinkingControl.NONE, true);
        }
        if (model.startsWith("gemini-2.5")) {
            return new ModelCapabilities(ThinkingControl.BUDGET, false);
        }
        if (model.startsWith("gemini-3")) {
            return new ModelCapabilities(ThinkingControl.LEVEL, false);
        }
        return new ModelCapabilities(ThinkingControl.UNKNOWN, false);
    }
}
