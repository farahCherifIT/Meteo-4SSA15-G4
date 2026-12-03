package com.meteo.airquality;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/air-quality")
@Tag(name = "Air Quality", description = "Microservice Qualite de l'air")
public class HelloController {

    // Le port permet de voir quelle instance repond (load balancing via la Gateway)
    @Value("${server.port}")
    private String port;

    @Operation(summary = "Endpoint hello du service Qualite de l'air")
    @ApiResponse(responseCode = "200", description = "Le service repond")
    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of(
                "service", "AIR-QUALITY-SERVICE",
                "message", "Hello from Air Quality service",
                "port", port);
    }
}
