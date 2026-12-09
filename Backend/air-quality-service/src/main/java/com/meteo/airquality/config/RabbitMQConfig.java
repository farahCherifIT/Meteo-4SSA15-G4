package com.meteo.airquality.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** Published by air-quality-service, consumed by notification-service. */
    public static final String AIR_QUALITY_DEGRADED_QUEUE = "airQualityDegradedQueue";

    @Bean
    public Queue airQualityDegradedQueue() {
        return new Queue(AIR_QUALITY_DEGRADED_QUEUE, true);
    }

    /** Events are sent as JSON. */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
