package com.meteo.airquality.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;


@Component("airQuality")
public class AirQualityHealthIndicator implements HealthIndicator {

    private final AtomicBoolean sourceAvailable = new AtomicBoolean(true);

    @Override
    public Health health() {
        Health.Builder builder = sourceAvailable.get() ? Health.up() : Health.down();
        return builder
                .withDetail("source", "capteurs qualite de l'air")
                .withDetail("message", sourceAvailable.get()
                        ? "Source de donnees disponible"
                        : "Source de donnees indisponible")
                .build();
    }

    public void setSourceAvailable(boolean available) {
        sourceAvailable.set(available);
    }
}
