package tn.esprit.risque.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.risque.dto.RiskRequest;
import tn.esprit.risque.entities.Risk;
import tn.esprit.risque.entities.RiskStatus;
import tn.esprit.risque.services.RiskService;

import java.util.List;

@RestController
@RequestMapping("/risque/risks")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @GetMapping
    public List<Risk> getAll(@RequestParam(required = false) Long cityId,
                             @RequestParam(required = false) RiskStatus status) {
        return riskService.findAll(cityId, status);
    }

    @GetMapping("/{id}")
    public Risk getById(@PathVariable Long id) {
        return riskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Risk create(@Valid @RequestBody RiskRequest request) {
        return riskService.create(request);
    }

    @PutMapping("/{id}")
    public Risk update(@PathVariable Long id, @Valid @RequestBody RiskRequest request) {
        return riskService.update(id, request);
    }

    @PatchMapping("/{id}/resolve")
    public Risk resolve(@PathVariable Long id) {
        return riskService.resolve(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        riskService.delete(id);
    }
}
