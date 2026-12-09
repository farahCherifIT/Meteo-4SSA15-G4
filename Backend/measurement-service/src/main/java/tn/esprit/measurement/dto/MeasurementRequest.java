package tn.esprit.measurement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import tn.esprit.measurement.entities.MeasurementSource;

import java.time.Instant;

public record MeasurementRequest(
        @NotNull Long stationId,
        @NotNull Long cityId,
        Instant timestamp,
        Double temperature,
        @DecimalMin("0") @DecimalMax("100") Double humidity,
        @DecimalMin("0") Double pressure,
        @DecimalMin("0") Double windSpeed,
        @Min(0) @Max(360) Integer windDirection,
        @DecimalMin("0") Double rainfall,
        @NotNull MeasurementSource source) {
}
