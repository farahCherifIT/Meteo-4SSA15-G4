package com.meteo.airquality.controller;

import com.meteo.airquality.entity.Pollutant;
import com.meteo.airquality.service.PollutantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/air-quality/pollutants")
@Tag(name = "Polluants", description = "CRUD des polluants surveilles")
public class PollutantController {

    private final PollutantService service;

    public PollutantController(PollutantService service) {
        this.service = service;
    }

    @Operation(summary = "Lister les polluants")
    @GetMapping
    public List<Pollutant> getAll() {
        return service.findAll();
    }

    @Operation(summary = "Recuperer un polluant par ID")
    @ApiResponse(responseCode = "200", description = "Polluant trouve")
    @ApiResponse(responseCode = "404", description = "Polluant introuvable")
    @GetMapping("/{id}")
    public Pollutant getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Ajouter un polluant")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pollutant create(@Valid @RequestBody Pollutant pollutant) {
        return service.create(pollutant);
    }

    @Operation(summary = "Modifier un polluant")
    @PutMapping("/{id}")
    public Pollutant update(@PathVariable Long id, @Valid @RequestBody Pollutant pollutant) {
        return service.update(id, pollutant);
    }

    @Operation(summary = "Supprimer un polluant")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
