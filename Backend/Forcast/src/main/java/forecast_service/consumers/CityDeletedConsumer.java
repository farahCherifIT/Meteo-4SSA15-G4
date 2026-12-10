package forecast_service.consumers;

import forecast_service.config.RabbitMQConfig;
import forecast_service.events.CityDeletedEvent;
import forecast_service.repositories.ForecastRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** A city deleted in station-service: its forecasts are removed here (no orphan data). */
@Slf4j
@Component
@RequiredArgsConstructor
public class CityDeletedConsumer {

    private final ForecastRepository forecastRepository;

    @Transactional
    @RabbitListener(queues = RabbitMQConfig.CITY_DELETED_QUEUE)
    public void onCityDeleted(CityDeletedEvent event) {
        log.info("CityDeletedEvent received: {}", event);
        long deleted = forecastRepository.deleteByCityId(event.cityId());
        log.info("{} forecast(s) deleted for city {} ({})", deleted, event.cityId(), event.name());
    }
}
