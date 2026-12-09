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
public class Risk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private RiskType riskType;

    @Enumerated(EnumType.STRING)
    private RiskLevel level;

    @Enumerated(EnumType.STRING)
    private RiskStatus status;

    private String message;
    private Double measuredValue;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;

    // Reference to City and Station (station-service)
    private Long cityId;
    private Long stationId;

    // Reference to RiskRule (same service)
    private Long ruleId;
}
