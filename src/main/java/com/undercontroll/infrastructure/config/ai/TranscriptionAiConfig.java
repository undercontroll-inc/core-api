package com.undercontroll.infrastructure.config.ai;

import com.undercontroll.application.port.out.AudioTranscriptionGateway;
import com.undercontroll.infrastructure.metrics.AiMetricsAdapter;
import com.undercontroll.infrastructure.metrics.FeatureMetrics;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;
import com.undercontroll.infrastructure.ai.OpenAiAudioTranscriptionAdapter;
import com.undercontroll.infrastructure.ai.GeminiAudioTranscriptionAdapter;

@Configuration
@ConditionalOnAiFeature("transcription")
public class TranscriptionAiConfig {

    @Bean
    AiFeatureSettings transcriptionAiSettings(
            @Value("${undercontroll.ai.transcription.provider:none}") String provider,
            @Value("${undercontroll.ai.transcription.model:}") String model,
            @Value("${undercontroll.ai.transcription.timeout:60s}") Duration timeout,
            @Value("${undercontroll.ai.transcription.thinking:minimal}") String thinking
    ) {
        return AiFeatureSettings.transcription("transcription", provider, model, timeout, thinking);
    }

    @Bean
    AudioTranscriptionGateway audioTranscriptionGateway(
            ChatModelFactory chatModelFactory,
            AiMetricsAdapter aiMetrics,
            @Qualifier("transcriptionAiSettings") AiFeatureSettings settings
    ) {
        FeatureMetrics metrics = aiMetrics.feature(settings);
        if (settings.provider() == AiProvider.OPENAI) {
            OpenAiAudioTranscriptionModel model = new OpenAiAudioTranscriptionModel(
                    chatModelFactory.openAiAudioApi(settings),
                    OpenAiAudioTranscriptionAdapter.options(settings.model()),
                    ChatModelFactory.noRetry()
            );
            return new OpenAiAudioTranscriptionAdapter(model, settings.model(), metrics);
        }
        return new GeminiAudioTranscriptionAdapter(chatModelFactory.geminiClient(settings), settings, metrics);
    }
}
