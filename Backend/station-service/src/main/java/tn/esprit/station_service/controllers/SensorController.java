package tn.esprit.station_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.station_service.dto.SensorRequest;
import tn.esprit.station_service.entities.Sensor;
import tn.esprit.station_service.services.SensorService;

import java.util.List;

@RestController
@RequestMapping("/stations/sensors")
@RequiredArgsConstructor
public class SensorController {

    private final SensorService sensorService;

    @GetMapping
    public List<Sensor> getAll(@RequestParam(required = false) Long stationId) {
        return sensorService.findAll(stationId);
    }

    @GetMapping("/{id}")
    public Sensor getById(@PathVariable Long id) {
        return sensorService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sensor create(@Valid @RequestBody SensorRequest request) {
        return sensorService.create(request);
    }

    @PutMapping("/{id}")
    public Sensor update(@PathVariable Long id, @Valid @RequestBody SensorRequest request) {
        return sensorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sensorService.delete(id);
    }
}
