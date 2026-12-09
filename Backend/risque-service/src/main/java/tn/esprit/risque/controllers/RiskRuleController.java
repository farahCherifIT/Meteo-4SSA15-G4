package tn.esprit.risque.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.risque.dto.RiskRuleRequest;
import tn.esprit.risque.entities.RiskRule;
import tn.esprit.risque.services.RiskRuleService;

import java.util.List;

@RestController
@RequestMapping("/risque/rules")
@RequiredArgsConstructor
public class RiskRuleController {

    private final RiskRuleService ruleService;

    @GetMapping
    public List<RiskRule> getAll(@RequestParam(required = false) Long cityId,
                                 @RequestParam(required = false) Boolean active) {
        return ruleService.findAll(cityId, active);
    }

    @GetMapping("/{id}")
    public RiskRule getById(@PathVariable Long id) {
        return ruleService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RiskRule create(@Valid @RequestBody RiskRuleRequest request) {
        return ruleService.create(request);
    }

    @PutMapping("/{id}")
    public RiskRule update(@PathVariable Long id, @Valid @RequestBody RiskRuleRequest request) {
        return ruleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ruleService.delete(id);
    }
}
