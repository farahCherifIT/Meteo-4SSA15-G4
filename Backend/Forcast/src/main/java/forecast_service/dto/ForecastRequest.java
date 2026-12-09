package forecast_service.dto;

import forecast_service.entities.WeatherCondition;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ForecastRequest(
        @NotNull Long cityId,
        @NotNull LocalDate forecastDate,
        @NotNull Double minTemp,
        @NotNull Double maxTemp,
        @DecimalMin("0") @DecimalMax("100") Double humidity,
        @DecimalMin("0") Double windSpeed,
        @Min(0) @Max(100) Integer precipitationProbability,
        @NotNull WeatherCondition condition,
        String source) {
}
