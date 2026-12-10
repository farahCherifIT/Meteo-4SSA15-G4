package tn.esprit.station_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** station-service -> forecast-service : a city was deleted. */
    public static final String CITY_DELETED_QUEUE = "cityDeletedQueue";

    /** Declared here too, so no event is lost if the consumer is not started yet. */
    @Bean
    public Queue cityDeletedQueue() {
        return new Queue(CITY_DELETED_QUEUE, true);
    }

    /** Events are sent as JSON. */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
