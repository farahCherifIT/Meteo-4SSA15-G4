package tn.esprit.risque.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.risque.dto.RiskRuleRequest;
import tn.esprit.risque.entities.RiskRule;
import tn.esprit.risque.exceptions.ConflictException;
import tn.esprit.risque.exceptions.ResourceNotFoundException;
import tn.esprit.risque.repositories.RiskRepository;
import tn.esprit.risque.repositories.RiskRuleRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskRuleService {

    private final RiskRuleRepository ruleRepository;
    private final RiskRepository riskRepository;
    private final ReferenceChecker references;

    public List<RiskRule> findAll(Long cityId, Boolean active) {
        if (cityId != null && active != null) {
            return ruleRepository.findByCityIdAndActive(cityId, active);
        }
        if (cityId != null) {
            return ruleRepository.findByCityId(cityId);
        }
        if (active != null) {
            return ruleRepository.findByActive(active);
        }
        return ruleRepository.findAll();
    }

    public RiskRule findById(Long id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RiskRule", id));
    }

    public RiskRule create(RiskRuleRequest request) {
        checkReferences(request);
        RiskRule rule = new RiskRule();
        rule.setCreatedAt(LocalDateTime.now());
        return ruleRepository.save(apply(rule, request));
    }

    public RiskRule update(Long id, RiskRuleRequest request) {
        checkReferences(request);
        return ruleRepository.save(apply(findById(id), request));
    }

    public void delete(Long id) {
        RiskRule rule = findById(id);
        if (riskRepository.existsByRuleId(id)) {
            throw new ConflictException("RiskRule " + id + " still has risks");
        }
        ruleRepository.delete(rule);
    }

    private void checkReferences(RiskRuleRequest request) {
        references.requireCity(request.cityId());
        references.requireUser(request.createdBy());
    }

    private RiskRule apply(RiskRule rule, RiskRuleRequest r) {
        rule.setName(r.name());
        rule.setRiskType(r.riskType());
        rule.setMeasureType(r.measureType());
        rule.setOperator(r.operator());
        rule.setThreshold(r.threshold());
        rule.setLevel(r.level());
        rule.setActive(r.active() == null || r.active());
        rule.setCityId(r.cityId());
        rule.setCreatedBy(r.createdBy());
        return rule;
    }
}
