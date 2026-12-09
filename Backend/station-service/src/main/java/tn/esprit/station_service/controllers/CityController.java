package tn.esprit.station_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.station_service.dto.CityRequest;
import tn.esprit.station_service.entities.City;
import tn.esprit.station_service.services.CityService;

import java.util.List;

@RestController
@RequestMapping("/stations/cities")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;

    @GetMapping
    public List<City> getAll() {
        return cityService.findAll();
    }

    @GetMapping("/{id}")
    public City getById(@PathVariable Long id) {
        return cityService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public City create(@Valid @RequestBody CityRequest request) {
        return cityService.create(request);
    }

    @PutMapping("/{id}")
    public City update(@PathVariable Long id, @Valid @RequestBody CityRequest request) {
        return cityService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        cityService.delete(id);
    }
}
