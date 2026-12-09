package tn.esprit.risque.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** Consumed by risque-service. */
    public static final String MEASUREMENT_CREATED_QUEUE = "measurementCreatedQueue";

    /** Published by risque-service, consumed by notification-service. */
    public static final String RISK_DETECTED_QUEUE = "riskDetectedQueue";

    @Bean
    public Queue measurementCreatedQueue() {
        return new Queue(MEASUREMENT_CREATED_QUEUE, true);
    }

    @Bean
    public Queue riskDetectedQueue() {
        return new Queue(RISK_DETECTED_QUEUE, true);
    }

    /** Events are sent and received as JSON. */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
