package tn.esprit.risque.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.risque.dto.RiskRequest;
import tn.esprit.risque.entities.Risk;
import tn.esprit.risque.entities.RiskStatus;
import tn.esprit.risque.events.RiskEventPublisher;
import tn.esprit.risque.exceptions.ResourceNotFoundException;
import tn.esprit.risque.repositories.RiskRepository;
import tn.esprit.risque.repositories.RiskRuleRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskService {

    private final RiskRepository riskRepository;
    private final RiskRuleRepository ruleRepository;
    private final RiskEventPublisher eventPublisher;
    private final ReferenceChecker references;

    public List<Risk> findAll(Long cityId, RiskStatus status) {
        if (cityId != null && status != null) {
            return riskRepository.findByCityIdAndStatus(cityId, status);
        }
        if (cityId != null) {
            return riskRepository.findByCityId(cityId);
        }
        if (status != null) {
            return riskRepository.findByStatus(status);
        }
        return riskRepository.findAll();
    }

    public Risk findById(Long id) {
        return riskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk", id));
    }

    public Risk create(RiskRequest request) {
        checkReferences(request);
        checkRule(request.ruleId());
        return saveAndPublish(apply(new Risk(), request));
    }

    public Risk update(Long id, RiskRequest request) {
        checkReferences(request);
        Risk risk = findById(id);
        checkRule(request.ruleId());
        return riskRepository.save(apply(risk, request));
    }

    /** Marks a risk as RESOLVED and sets resolvedAt. */
    public Risk resolve(Long id) {
        Risk risk = findById(id);
        risk.setStatus(RiskStatus.RESOLVED);
        if (risk.getResolvedAt() == null) {
            risk.setResolvedAt(LocalDateTime.now());
        }
        return riskRepository.save(risk);
    }

    public void delete(Long id) {
        riskRepository.delete(findById(id));
    }

    /** Saves a new risk and publishes RiskDetectedEvent (used by the API and by the evaluation). */
    public Risk saveAndPublish(Risk risk) {
        Risk saved = riskRepository.save(risk);
        eventPublisher.publishRiskDetected(saved);
        return saved;
    }

    private void checkReferences(RiskRequest request) {
        references.requireCity(request.cityId());
        references.requireStation(request.stationId());
    }

    private void checkRule(Long ruleId) {
        if (!ruleRepository.existsById(ruleId)) {
            throw new ResourceNotFoundException("RiskRule", ruleId);
        }
    }

    private Risk apply(Risk risk, RiskRequest r) {
        risk.setRiskType(r.riskType());
        risk.setLevel(r.level());
        risk.setStatus(r.status() == null ? RiskStatus.ACTIVE : r.status());
        risk.setMessage(r.message());
        risk.setMeasuredValue(r.measuredValue());
        risk.setDetectedAt(r.detectedAt() != null ? r.detectedAt()
                : risk.getDetectedAt() != null ? risk.getDetectedAt() : LocalDateTime.now());
        if (risk.getStatus() == RiskStatus.RESOLVED && risk.getResolvedAt() == null) {
            risk.setResolvedAt(LocalDateTime.now());
        }
        if (risk.getStatus() == RiskStatus.ACTIVE) {
            risk.setResolvedAt(null);
        }
        risk.setCityId(r.cityId());
        risk.setStationId(r.stationId());
        risk.setRuleId(r.ruleId());
        return risk;
    }
}
