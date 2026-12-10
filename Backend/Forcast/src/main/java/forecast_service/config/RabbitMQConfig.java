package forecast_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** station-service -> forecast-service (consumed here). */
    public static final String CITY_DELETED_QUEUE = "cityDeletedQueue";

    /** forecast-service -> notification-service (published here). */
    public static final String SEVERE_FORECAST_QUEUE = "severeForecastQueue";

    @Bean
    public Queue cityDeletedQueue() {
        return new Queue(CITY_DELETED_QUEUE, true);
    }

    @Bean
    public Queue severeForecastQueue() {
        return new Queue(SEVERE_FORECAST_QUEUE, true);
    }

    /** Events are exchanged as JSON. */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
