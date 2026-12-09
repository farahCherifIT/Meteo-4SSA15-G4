package tn.esprit.station_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.station_service.entities.SensorStatus;
import tn.esprit.station_service.entities.SensorType;

import java.time.LocalDate;

public record SensorRequest(
        @NotNull SensorType type,
        String model,
        @NotBlank String unit,
        @NotNull SensorStatus status,
        LocalDate installedAt,
        @NotNull Long stationId) {
}
