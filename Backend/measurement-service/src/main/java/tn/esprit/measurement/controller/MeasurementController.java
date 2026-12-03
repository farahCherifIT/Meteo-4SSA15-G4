package tn.esprit.measurement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/measurements")
@Tag(name = "Measurement", description = "Gestion des mesures meteo")
public class MeasurementController {

    @Value("${server.port}")
    private String port;

    @Operation(summary = "Message de test du service Measurement")
    @ApiResponse(responseCode = "200", description = "Service disponible")
    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of(
                "message", "Hello from Measurement service",
                "port", port);
    }
}