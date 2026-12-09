package tn.esprit.risque.services;

import tn.esprit.risque.entities.ComparisonOperator;
import tn.esprit.risque.entities.Risk;
import tn.esprit.risque.entities.RiskRule;
import tn.esprit.risque.entities.RiskStatus;
import tn.esprit.risque.events.MeasurementCreatedEvent;
import tn.esprit.risque.repositories.RiskRepository;
import tn.esprit.risque.repositories.RiskRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Evaluates a measurement against the active rules of its city. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiskEvaluationService {

    private final RiskRuleRepository ruleRepository;
    private final RiskRepository riskRepository;
    private final RiskService riskService;

    public void evaluate(MeasurementCreatedEvent event) {
        for (RiskRule rule : ruleRepository.findByCityIdAndActive(event.cityId(), true)) {
            if (rule.getMeasureType() != event.measureType()
                    || !matches(rule.getOperator(), event.value(), rule.getThreshold())) {
                continue;
            }
            // one ACTIVE risk per rule and station: no duplicate while it is still active
            if (riskRepository.existsByRuleIdAndStationIdAndStatus(
                    rule.getId(), event.stationId(), RiskStatus.ACTIVE)) {
                log.info("Rule {} already has an ACTIVE risk for station {}", rule.getId(), event.stationId());
                continue;
            }
            Risk risk = new Risk();
            risk.setRiskType(rule.getRiskType());
            risk.setLevel(rule.getLevel());
            risk.setStatus(RiskStatus.ACTIVE);
            risk.setMessage(rule.getName() + ": " + event.measureType() + " " + event.value()
                    + " " + rule.getOperator() + " " + rule.getThreshold());
            risk.setMeasuredValue(event.value());
            risk.setDetectedAt(event.measuredAt() != null ? event.measuredAt() : LocalDateTime.now());
            risk.setCityId(event.cityId());
            risk.setStationId(event.stationId());
            risk.setRuleId(rule.getId());
            riskService.saveAndPublish(risk);
        }
    }

    private boolean matches(ComparisonOperator operator, double value, double threshold) {
        return switch (operator) {
            case GREATER_THAN -> value > threshold;
            case GREATER_OR_EQUAL -> value >= threshold;
            case LESS_THAN -> value < threshold;
            case LESS_OR_EQUAL -> value <= threshold;
        };
    }
}
