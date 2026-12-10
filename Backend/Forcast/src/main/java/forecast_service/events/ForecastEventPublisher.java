package forecast_service.events;

import forecast_service.config.RabbitMQConfig;
import forecast_service.entities.Forecast;
import forecast_service.entities.WeatherCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForecastEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /** Sends a SevereForecastEvent only if the forecast announces dangerous weather. */
    public void publishIfSevere(Forecast f) {
        List<String> reasons = new ArrayList<>();
        if (f.getCondition() == WeatherCondition.STORMY) reasons.add("tempete");
        if (f.getCondition() == WeatherCondition.SNOWY) reasons.add("neige");
        if (f.getMaxTemp() != null && f.getMaxTemp() >= 40) reasons.add("chaleur " + f.getMaxTemp() + " C");
        if (f.getMinTemp() != null && f.getMinTemp() <= 0) reasons.add("gel " + f.getMinTemp() + " C");
        if (f.getPrecipitationProbability() != null && f.getPrecipitationProbability() >= 80)
            reasons.add("pluie " + f.getPrecipitationProbability() + " %");
        if (f.getWindSpeed() != null && f.getWindSpeed() >= 70) reasons.add("vent " + f.getWindSpeed() + " km/h");
        if (reasons.isEmpty()) {
            return;
        }
        boolean critical = f.getCondition() == WeatherCondition.STORMY
                || (f.getMaxTemp() != null && f.getMaxTemp() >= 45) || reasons.size() >= 3;
        SevereForecastEvent event = new SevereForecastEvent(
                f.getId(), f.getCityId(), f.getForecastDate(), f.getCondition().name(),
                critical ? "CRITICAL" : "HIGH",
                "Prevision du " + f.getForecastDate() + " : " + String.join(", ", reasons));
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.SEVERE_FORECAST_QUEUE, event);
            log.info("SevereForecastEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("RabbitMQ unavailable, SevereForecastEvent not sent: {}", e.getMessage());
        }
    }
}
