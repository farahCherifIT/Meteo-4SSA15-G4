package tn.esprit.station_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.station_service.entities.StationStatus;

import java.time.LocalDate;

public record StationRequest(
        @NotBlank String code,
        @NotBlank String name,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        Double altitude,
        @NotNull StationStatus status,
        LocalDate installedAt,
        @NotNull Long cityId) {
}
