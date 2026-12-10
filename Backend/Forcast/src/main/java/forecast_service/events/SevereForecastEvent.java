package forecast_service.events;

import java.time.LocalDate;

/** Published when a new forecast announces dangerous weather for a city. */
public record SevereForecastEvent(
        Long forecastId,
        Long cityId,
        LocalDate forecastDate,
        String condition,
        String level,
        String message) {
}
