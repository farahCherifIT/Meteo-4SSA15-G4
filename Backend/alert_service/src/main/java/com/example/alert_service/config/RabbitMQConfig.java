package com.example.alert_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String AIR_QUALITY_QUEUE = "airQualityQueue";

    /** Queue durable : sa definition survit au redemarrage de RabbitMQ. */
    @Bean
    public Queue airQualityQueue() {
        return new Queue(AIR_QUALITY_QUEUE, true);
    }
}
