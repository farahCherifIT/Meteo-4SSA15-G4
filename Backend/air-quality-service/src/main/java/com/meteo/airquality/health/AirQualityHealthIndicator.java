package com.meteo.airquality.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * TP Actuator : HealthIndicator personnalise.
 * Il apparait dans /actuator/health sous le nom "airQuality".
 * Avec eureka.client.healthcheck.enabled=true, son statut remonte dans Eureka.
 */
@Component("airQuality")
public class AirQualityHealthIndicator implements HealthIndicator {

    // Simule la source des donnees de pollution (capteurs / API externe)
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
