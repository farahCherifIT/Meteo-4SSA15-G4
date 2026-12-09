package com.meteo.user_service.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteLocationRequest(@NotNull Long cityId) {
}
