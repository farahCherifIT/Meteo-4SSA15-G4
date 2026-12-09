package tn.esprit.risque.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.risque.entities.RiskLevel;
import tn.esprit.risque.entities.RiskStatus;
import tn.esprit.risque.entities.RiskType;

import java.time.LocalDateTime;

public record RiskRequest(
        @NotNull RiskType riskType,
        @NotNull RiskLevel level,
        RiskStatus status,
        String message,
        @NotNull Double measuredValue,
        LocalDateTime detectedAt,
        @NotNull Long cityId,
        @NotNull Long stationId,
        @NotNull Long ruleId) {
}
