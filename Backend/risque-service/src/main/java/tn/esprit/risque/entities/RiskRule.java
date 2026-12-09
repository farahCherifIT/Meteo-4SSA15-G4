package tn.esprit.risque.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RiskRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private RiskType riskType;

    @Enumerated(EnumType.STRING)
    private MeasureType measureType;

    @Enumerated(EnumType.STRING)
    private ComparisonOperator operator;

    private Double threshold;

    @Enumerated(EnumType.STRING)
    private RiskLevel level;

    private Boolean active;

    // Reference to City (station-service)
    private Long cityId;

    // Reference to User (user-service)
    private Long createdBy;

    private LocalDateTime createdAt;
}
