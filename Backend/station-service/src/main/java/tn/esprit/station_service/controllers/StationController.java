package tn.esprit.station_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.station_service.dto.StationRequest;
import tn.esprit.station_service.entities.Station;
import tn.esprit.station_service.services.StationService;

import java.util.List;

@RestController
@RequestMapping("/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    // port of the instance that answers (used for the load balancing demo)
    @Value("${server.port}")
    private String port;

    @GetMapping("/hello")
    public String hello() {
        return "Hello from station-service on port " + port;
    }

    @GetMapping
    public List<Station> getAll(@RequestParam(required = false) Long cityId) {
        return stationService.findAll(cityId);
    }

    @GetMapping("/{id}")
    public Station getById(@PathVariable Long id) {
        return stationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Station create(@Valid @RequestBody StationRequest request) {
        return stationService.create(request);
    }

    @PutMapping("/{id}")
    public Station update(@PathVariable Long id, @Valid @RequestBody StationRequest request) {
        return stationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        stationService.delete(id);
    }
}
