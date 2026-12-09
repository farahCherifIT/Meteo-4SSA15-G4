package tn.esprit.measurement.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.measurement.dto.MeasurementRequest;
import tn.esprit.measurement.entities.Measurement;
import tn.esprit.measurement.services.MeasurementService;

import java.util.List;

@RestController
@RequestMapping("/measurements")
@RequiredArgsConstructor
public class MeasurementController {

    private final MeasurementService measurementService;

    @GetMapping
    public List<Measurement> getAll(@RequestParam(required = false) Long stationId,
                                    @RequestParam(required = false) Long cityId) {
        return measurementService.findAll(stationId, cityId);
    }

    @GetMapping("/latest")
    public Measurement getLatest(@RequestParam Long stationId) {
        return measurementService.findLatest(stationId);
    }

    @GetMapping("/{id}")
    public Measurement getById(@PathVariable Long id) {
        return measurementService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Measurement create(@Valid @RequestBody MeasurementRequest request) {
        return measurementService.create(request);
    }

    @PutMapping("/{id}")
    public Measurement update(@PathVariable Long id, @Valid @RequestBody MeasurementRequest request) {
        return measurementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        measurementService.delete(id);
    }
}
