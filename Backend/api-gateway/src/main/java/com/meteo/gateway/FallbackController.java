package com.meteo.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

/** Bonus : reponse de repli quand le circuit breaker airQualityCB est ouvert. */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/air-quality")
    public Mono<ResponseEntity<Map<String, Object>>> airQualityFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "message", "Service Qualite de l'air temporairement indisponible",
                "degraded", true)));
    }
}
