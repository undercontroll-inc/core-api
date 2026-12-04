package com.undercontroll.application.usecase.chat;

import com.undercontroll.domain.repository.ConversationRepository;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;

@TestConfiguration
@org.springframework.context.annotation.Import(com.undercontroll.infrastructure.config.UseCaseCacheConfiguration.class)
@EnableCaching
class ConversationReadQueryCacheTestConfig {

    @Bean
    CacheManager cacheManager() {
        return new ConcurrentMapCacheManager();
    }

    @Bean
    ConversationReadQuery conversationReadQuery(ConversationRepository conversations) {
        return new ConversationReadQuery(conversations);
    }
}
