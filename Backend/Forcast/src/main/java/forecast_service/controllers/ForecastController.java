package forecast_service.controllers;

import forecast_service.dto.ForecastRequest;
import forecast_service.entities.Forecast;
import forecast_service.services.ForecastService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/forecasts")
@RequiredArgsConstructor
public class ForecastController {

    private final ForecastService forecastService;

    @GetMapping
    public List<Forecast> getAll(@RequestParam(required = false) Long cityId,
                                 @RequestParam(required = false)
                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return forecastService.findAll(cityId, date);
    }

    @GetMapping("/{id}")
    public Forecast getById(@PathVariable Long id) {
        return forecastService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Forecast create(@Valid @RequestBody ForecastRequest request) {
        return forecastService.create(request);
    }

    @PutMapping("/{id}")
    public Forecast update(@PathVariable Long id, @Valid @RequestBody ForecastRequest request) {
        return forecastService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        forecastService.delete(id);
    }
}
