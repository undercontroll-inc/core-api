package com.undercontroll.infrastructure.config;

import com.undercontroll.application.usecase.transaction.DashboardReadTransactions;
import com.undercontroll.application.usecase.transaction.ComponentAliasTransactions;
import com.undercontroll.application.usecase.transaction.ComponentPartTransactions;
import com.undercontroll.application.usecase.transaction.ConversationTransactions;
import com.undercontroll.application.usecase.transaction.ConversationAppendTransactions;
import com.undercontroll.application.usecase.transaction.DemandTransactions;
import com.undercontroll.application.usecase.transaction.InsightJobTransactions;
import com.undercontroll.application.usecase.transaction.OrderItemTransactions;
import com.undercontroll.application.usecase.transaction.OrderPhotoTransactions;
import com.undercontroll.application.usecase.transaction.OrderStatusEventTransactions;
import com.undercontroll.application.usecase.transaction.OrderTransactions;
import com.undercontroll.application.usecase.transaction.RefreshTokenTransactions;
import com.undercontroll.application.usecase.transaction.StockImportTransactions;
import com.undercontroll.application.usecase.transaction.TicketDeliveryTransactions;
import com.undercontroll.application.usecase.transaction.TicketTransactions;
import com.undercontroll.application.usecase.transaction.UploadIntentTransactions;
import com.undercontroll.infrastructure.persistence.adapter.ComponentAliasRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.ComponentPartRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.ConversationRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.DemandRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.InsightJobRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.OrderItemRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.OrderPhotoRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.OrderRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.OrderStatusEventRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.RefreshTokenRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.StockImportRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.TicketDeliveryRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.TicketRepositoryAdapter;
import com.undercontroll.infrastructure.persistence.adapter.UploadIntentRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration(proxyBeanMethods = false)
public class PersistenceTransactionConfiguration {

    @Bean
    @Primary
    DashboardReadTransactions dashboardReadTransactions(OrderRepositoryAdapter adapter) {
        return new DashboardReadTransactions(adapter);
    }

    @Bean
    @Primary
    ComponentAliasTransactions componentAliasTransactions(ComponentAliasRepositoryAdapter adapter) {
        return new ComponentAliasTransactions(adapter);
    }

    @Bean
    @Primary
    ComponentPartTransactions componentPartTransactions(ComponentPartRepositoryAdapter adapter) {
        return new ComponentPartTransactions(adapter);
    }

    @Bean
    @Primary
    ConversationTransactions conversationTransactions(ConversationRepositoryAdapter adapter, ConversationAppendTransactions appends) {
        return new ConversationTransactions(adapter, appends);
    }

    @Bean
    @Primary
    DemandTransactions demandTransactions(DemandRepositoryAdapter adapter) {
        return new DemandTransactions(adapter);
    }

    @Bean
    @Primary
    InsightJobTransactions insightJobTransactions(InsightJobRepositoryAdapter adapter) {
        return new InsightJobTransactions(adapter, adapter);
    }

    @Bean
    @Primary
    OrderItemTransactions orderItemTransactions(OrderItemRepositoryAdapter adapter) {
        return new OrderItemTransactions(adapter);
    }

    @Bean
    @Primary
    OrderPhotoTransactions orderPhotoTransactions(OrderPhotoRepositoryAdapter adapter) {
        return new OrderPhotoTransactions(adapter);
    }

    @Bean
    @Primary
    OrderTransactions orderTransactions(OrderRepositoryAdapter adapter) {
        return new OrderTransactions(adapter);
    }

    @Bean
    @Primary
    OrderStatusEventTransactions orderStatusEventTransactions(OrderStatusEventRepositoryAdapter adapter) {
        return new OrderStatusEventTransactions(adapter);
    }

    @Bean
    @Primary
    RefreshTokenTransactions refreshTokenTransactions(RefreshTokenRepositoryAdapter adapter) {
        return new RefreshTokenTransactions(adapter);
    }

    @Bean
    @Primary
    StockImportTransactions stockImportTransactions(StockImportRepositoryAdapter adapter) {
        return new StockImportTransactions(adapter);
    }

    @Bean
    @Primary
    TicketDeliveryTransactions ticketDeliveryTransactions(TicketDeliveryRepositoryAdapter adapter) {
        return new TicketDeliveryTransactions(adapter);
    }

    @Bean
    @Primary
    TicketTransactions ticketTransactions(TicketRepositoryAdapter adapter) {
        return new TicketTransactions(adapter);
    }

    @Bean
    @Primary
    UploadIntentTransactions uploadIntentTransactions(UploadIntentRepositoryAdapter adapter) {
        return new UploadIntentTransactions(adapter);
    }
}
