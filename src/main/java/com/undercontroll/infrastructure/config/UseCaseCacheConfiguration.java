package com.undercontroll.infrastructure.config;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.BeanFactoryCacheOperationSourceAdvisor;
import org.springframework.cache.interceptor.CacheInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.beans.factory.ObjectProvider;

@Configuration(proxyBeanMethods = false)
public class UseCaseCacheConfiguration {

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    UseCaseCacheOperations useCaseCacheOperations() {
        return new UseCaseCacheOperations();
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    CacheInterceptor useCaseCacheInterceptor(UseCaseCacheOperations operations, ObjectProvider<CachingConfigurer> configurers) {
        CacheInterceptor interceptor = new CacheInterceptor();
        interceptor.setCacheOperationSources(operations);
        interceptor.configure(() -> configurers.getIfAvailable() == null ? null : configurers.getObject().errorHandler(),
                null, null, null);
        return interceptor;
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    BeanFactoryCacheOperationSourceAdvisor useCaseCacheAdvisor(UseCaseCacheOperations operations,
                                                               CacheInterceptor useCaseCacheInterceptor) {
        BeanFactoryCacheOperationSourceAdvisor advisor = new BeanFactoryCacheOperationSourceAdvisor();
        advisor.setCacheOperationSource(operations);
        advisor.setAdvice(useCaseCacheInterceptor);
        return advisor;
    }
}
