package tn.esprit.risque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.risque.entities.ComparisonOperator;
import tn.esprit.risque.entities.MeasureType;
import tn.esprit.risque.entities.RiskLevel;
import tn.esprit.risque.entities.RiskType;

public record RiskRuleRequest(
        @NotBlank String name,
        @NotNull RiskType riskType,
        @NotNull MeasureType measureType,
        @NotNull ComparisonOperator operator,
        @NotNull Double threshold,
        @NotNull RiskLevel level,
        Boolean active,
        @NotNull Long cityId,
        @NotNull Long createdBy) {
}
