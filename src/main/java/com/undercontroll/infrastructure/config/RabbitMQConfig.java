package com.undercontroll.infrastructure.config;

import com.undercontroll.infrastructure.logging.MdcKeys;
import com.undercontroll.infrastructure.logging.RequestMdcFilter;
import org.slf4j.MDC;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setObservationEnabled(true);
        template.addBeforePublishPostProcessors(message -> {
            String requestId = MDC.get(MdcKeys.REQUEST_ID);
            if (requestId != null) message.getMessageProperties().setHeader(RequestMdcFilter.REQUEST_ID_HEADER, requestId);
            return message;
        });
        template.setMessageConverter(converter);
        return template;
    }
}
