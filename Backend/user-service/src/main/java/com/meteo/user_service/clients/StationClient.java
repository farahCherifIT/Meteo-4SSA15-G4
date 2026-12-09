package com.meteo.user_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/** Synchronous calls to station-service, discovered through Eureka. */
@FeignClient(name = "station-service")
public interface StationClient {

    @GetMapping("/stations/cities/{id}")
    Map<String, Object> getCity(@PathVariable("id") Long id);

    @GetMapping("/stations/{id}")
    Map<String, Object> getStation(@PathVariable("id") Long id);
}
