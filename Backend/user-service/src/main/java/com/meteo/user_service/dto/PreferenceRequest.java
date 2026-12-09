package com.meteo.user_service.dto;

import com.meteo.user_service.entities.TemperatureUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PreferenceRequest(
        @NotNull TemperatureUnit temperatureUnit,
        @NotBlank String language,
        @NotNull Boolean notificationsEnabled) {
}
