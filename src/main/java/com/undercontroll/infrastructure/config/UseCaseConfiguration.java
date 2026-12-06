package com.undercontroll.infrastructure.config;

import com.undercontroll.application.port.in.chat.LoadShopSnapshotUseCase;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.application.port.out.AudioTranscriptionGateway;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.ConversationMemoryGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.application.port.out.SuggestionStoreGateway;
import com.undercontroll.application.usecase.chat.AnaTurnPreparer;
import com.undercontroll.application.usecase.chat.GetChatSuggestionsService;
import com.undercontroll.application.usecase.order.GetPublicOrderService;
import com.undercontroll.application.usecase.transcription.TranscribeAudioService;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.repository.OrderStatusEventRepository;
import java.time.Clock;
import java.time.Duration;
import java.util.function.Supplier;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class UseCaseConfiguration {

    @Bean
    GetPublicOrderService publicOrderService(
            OrderRepository orderGateway,
            OrderStatusEventRepository statusEvents,
            OrderPhotoRepository photos,
            ObjectStorageGateway storage,
            ShopProfile shop,
            Clock clock,
            @Value("${undercontroll.public.link-ttl-after-delivery:60d}") Duration linkTtlAfterDelivery
    ) {
        return new GetPublicOrderService(orderGateway, statusEvents, photos, storage, shop, clock, linkTtlAfterDelivery);
    }

    @Bean
    GetChatSuggestionsService getChatSuggestionsService(
            SuggestionStoreGateway anaSuggestionStore,
            LoadShopSnapshotUseCase shopSnapshotLoader,
            CurrentUserIdGateway currentUserIdPort,
            @Value("${undercontroll.ai.ana.suggestion-count:4}") int suggestionCount
    ) {
        return new GetChatSuggestionsService(anaSuggestionStore, shopSnapshotLoader, currentUserIdPort, suggestionCount);
    }

    @Bean
    AnaTurnPreparer anaTurnPreparer(
            Supplier<AnaChatGateway> anaChatGateway,
            CurrentUserIdGateway currentUserIdPort,
            LoadShopSnapshotUseCase shopSnapshotLoader,
            OrderRepository orderGateway,
            ConversationMemoryGateway memory,
            ConversationRepository conversations,
            ConversationListVersionGateway listVersion,
            Clock clock,
            @Value("${undercontroll.ai.ana.lock-ttl:90s}") Duration lockTtl,
            @Value("${undercontroll.ai.ana.turn-timeout:60s}") Duration turnTimeout,
            @Value("${undercontroll.ai.ana.memory-window:10}") int historyWindow
    ) {
        return new AnaTurnPreparer(anaChatGateway, currentUserIdPort, shopSnapshotLoader, orderGateway, memory, conversations, listVersion, clock, lockTtl, turnTimeout, historyWindow);
    }

    @Bean
    TranscribeAudioService transcribeAudioService(
            Supplier<AudioTranscriptionGateway> audioTranscriptionGateway,
            @Value("${undercontroll.ai.transcription.max-duration:180s}") Duration maxDuration
    ) {
        return new TranscribeAudioService(audioTranscriptionGateway, maxDuration);
    }

    @Bean
    Supplier<AnaChatGateway> anaChatGatewayProvider(ObjectProvider<AnaChatGateway> gateway) {
        return gateway::getIfAvailable;
    }

    @Bean
    Supplier<AudioTranscriptionGateway> audioTranscriptionGatewayProvider(ObjectProvider<AudioTranscriptionGateway> gateway) {
        return gateway::getIfAvailable;
    }

    @Bean
    Supplier<InsightsLlmGateway> insightsLlmGatewayProvider(ObjectProvider<InsightsLlmGateway> gateway) {
        return gateway::getIfAvailable;
    }
}
