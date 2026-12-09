package tn.esprit.risque.events;

import tn.esprit.risque.entities.RiskLevel;
import tn.esprit.risque.entities.RiskType;

import java.time.LocalDateTime;

/** Published event (consumed by notification-service), see class-risque.png. */
public record RiskDetectedEvent(
        Long riskId,
        Long ruleId,
        Long cityId,
        RiskType riskType,
        RiskLevel level,
        String message,
        LocalDateTime detectedAt) {
}
