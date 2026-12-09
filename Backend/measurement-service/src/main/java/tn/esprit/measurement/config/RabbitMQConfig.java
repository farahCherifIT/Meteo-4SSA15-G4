package tn.esprit.measurement.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String MEASUREMENT_CREATED_QUEUE = "measurementCreatedQueue";

    /** Declared here too, so no event is lost if the consumer is not started yet. */
    @Bean
    public Queue measurementCreatedQueue() {
        return new Queue(MEASUREMENT_CREATED_QUEUE, true);
    }

    /** Events are sent as JSON. */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
