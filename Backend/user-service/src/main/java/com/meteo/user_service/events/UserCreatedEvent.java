package com.meteo.user_service.events;

import java.time.LocalDateTime;

public record UserCreatedEvent(Long userId, String email, LocalDateTime createdAt) {
}
