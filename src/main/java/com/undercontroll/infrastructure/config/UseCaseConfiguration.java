package com.undercontroll.infrastructure.config;

import com.undercontroll.application.port.in.chat.LoadShopSnapshotUseCase;
import com.undercontroll.application.port.in.stockimport.RunStockImportUseCase;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.application.port.out.AudioTranscriptionGateway;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.ConversationMemoryGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.application.port.out.InsightsLlmGateway;
import com.undercontroll.application.port.out.InvoiceExtractionGateway;
import com.undercontroll.application.port.out.LabelExtractionGateway;
import com.undercontroll.application.port.out.NfeXmlGateway;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.application.port.out.Sleeper;
import com.undercontroll.application.port.out.SuggestionStoreGateway;
import com.undercontroll.application.usecase.chat.AnaTurnPreparer;
import com.undercontroll.application.usecase.chat.GetChatSuggestionsService;
import com.undercontroll.application.usecase.order.OrderLifecycleService;
import com.undercontroll.application.usecase.order.PublicOrderService;
import com.undercontroll.application.usecase.stockimport.MatchStockComponentService;
import com.undercontroll.application.usecase.stockimport.ProcessStockImportsService;
import com.undercontroll.application.usecase.stockimport.RunStockImportService;
import com.undercontroll.application.usecase.transcription.TranscribeAudioService;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.repository.OrderStatusEventRepository;
import com.undercontroll.domain.repository.StockImportRepository;
import java.time.Clock;
import java.time.Duration;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class UseCaseConfiguration {

    @Bean
    PublicOrderService publicOrderService(
            OrderRepository orderGateway,
            OrderStatusEventRepository statusEvents,
            OrderPhotoRepository photos,
            ObjectStorageGateway storage,
            OrderLifecycleService lifecycle,
            ShopProfile shop,
            Clock clock,
            @Value("${undercontroll.public.link-ttl-after-delivery:60d}") Duration linkTtlAfterDelivery
    ) {
        return new PublicOrderService(orderGateway, statusEvents, photos, storage, lifecycle, shop, clock, linkTtlAfterDelivery);
    }

    @Bean
    RunStockImportService runStockImportService(
            StockImportRepository stockImportGateway,
            Supplier<InvoiceExtractionGateway> invoiceExtractionGateway,
            NfeXmlGateway nfeXmlGateway,
            ObjectStorageGateway storage,
            MatchStockComponentService componentMatcher,
            Sleeper sleeper,
            RandomGenerator random,
            Clock clock,
            @Value("${undercontroll.ai.stock-import.job-deadline:90s}") Duration deadline
    ) {
        return new RunStockImportService(stockImportGateway, invoiceExtractionGateway, nfeXmlGateway, storage, componentMatcher, sleeper, random, clock, deadline);
    }

    @Bean
    ProcessStockImportsService processStockImportsService(
            StockImportRepository stockImportGateway,
            RunStockImportUseCase runStockImportPort,
            @Value("${undercontroll.ai.stock-import.lease-duration:3m}") Duration leaseDuration,
            Clock clock
    ) {
        return new ProcessStockImportsService(stockImportGateway, runStockImportPort, leaseDuration, clock);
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

    @Bean
    Supplier<InvoiceExtractionGateway> invoiceExtractionGatewayProvider(ObjectProvider<InvoiceExtractionGateway> gateway) {
        return gateway::getIfAvailable;
    }

    @Bean
    Supplier<LabelExtractionGateway> labelExtractionGatewayProvider(ObjectProvider<LabelExtractionGateway> gateway) {
        return gateway::getIfAvailable;
    }
}
