package com.meteo.airquality.controller;

import com.meteo.airquality.entity.AirQualityMeasurement;
import com.meteo.airquality.service.AirQualityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/air-quality/measurements")
@Tag(name = "Mesures", description = "CRUD des mesures de qualite de l'air")
public class AirQualityMeasurementController {

    private final AirQualityMeasurementService service;

    public AirQualityMeasurementController(AirQualityMeasurementService service) {
        this.service = service;
    }

    @Operation(summary = "Lister toutes les mesures")
    @GetMapping
    public List<AirQualityMeasurement> getAll() {
        return service.findAll();
    }

    @Operation(summary = "Recuperer une mesure par ID")
    @ApiResponse(responseCode = "200", description = "Mesure trouvee")
    @ApiResponse(responseCode = "404", description = "Mesure introuvable")
    @GetMapping("/{id}")
    public AirQualityMeasurement getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Lister les mesures d'une ville")
    @GetMapping("/city/{city}")
    public List<AirQualityMeasurement> getByCity(@PathVariable String city) {
        return service.findByCity(city);
    }

    @Operation(summary = "Ajouter une mesure (le niveau est calcule a partir de l'AQI)")
    @ApiResponse(responseCode = "201", description = "Mesure creee")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AirQualityMeasurement create(@Valid @RequestBody AirQualityMeasurement measurement) {
        return service.create(measurement);
    }

    @Operation(summary = "Modifier une mesure")
    @PutMapping("/{id}")
    public AirQualityMeasurement update(@PathVariable Long id, @Valid @RequestBody AirQualityMeasurement measurement) {
        return service.update(id, measurement);
    }

    @Operation(summary = "Supprimer une mesure")
    @ApiResponse(responseCode = "204", description = "Mesure supprimee")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
