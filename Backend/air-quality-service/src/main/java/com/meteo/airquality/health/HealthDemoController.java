package com.meteo.airquality.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demo pour le TP Actuator : simuler une panne et observer le passage UP -> DOWN
 * dans /actuator/health puis dans le dashboard Eureka (environ 30 s).
 */
@RestController
@RequestMapping("/api/air-quality/health-demo")
@Tag(name = "Health demo", description = "Simuler une panne pour le TP Actuator")
public class HealthDemoController {

    private final AirQualityHealthIndicator indicator;

    public HealthDemoController(AirQualityHealthIndicator indicator) {
        this.indicator = indicator;
    }

    @Operation(summary = "down = simuler une panne, up = retablir")
    @PostMapping("/{state}")
    public Map<String, String> setState(@PathVariable String state) {
        boolean up = !"down".equalsIgnoreCase(state);
        indicator.setSourceAvailable(up);
        return Map.of("airQuality", up ? "UP" : "DOWN");
    }
}
