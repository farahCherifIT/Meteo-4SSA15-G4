package tn.esprit.station_service.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.station_service.config.RabbitMQConfig;
import tn.esprit.station_service.entities.City;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CityEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /** Called after the city is deleted from PostgreSQL. */
    public void publishCityDeleted(City city) {
        CityDeletedEvent event = new CityDeletedEvent(city.getId(), city.getName(), LocalDateTime.now());
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.CITY_DELETED_QUEUE, event);
            log.info("CityDeletedEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("RabbitMQ unavailable, CityDeletedEvent not sent: {}", e.getMessage());
        }
    }
}
