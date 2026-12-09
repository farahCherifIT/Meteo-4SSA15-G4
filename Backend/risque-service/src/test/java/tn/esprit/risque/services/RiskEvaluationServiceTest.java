package tn.esprit.risque.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.risque.entities.ComparisonOperator;
import tn.esprit.risque.entities.MeasureType;
import tn.esprit.risque.entities.Risk;
import tn.esprit.risque.entities.RiskLevel;
import tn.esprit.risque.entities.RiskRule;
import tn.esprit.risque.entities.RiskStatus;
import tn.esprit.risque.entities.RiskType;
import tn.esprit.risque.events.MeasurementCreatedEvent;
import tn.esprit.risque.repositories.RiskRepository;
import tn.esprit.risque.repositories.RiskRuleRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskEvaluationServiceTest {

    @Mock
    private RiskRuleRepository ruleRepository;
    @Mock
    private RiskRepository riskRepository;
    @Mock
    private RiskService riskService;

    private RiskEvaluationService service;

    @BeforeEach
    void setUp() {
        service = new RiskEvaluationService(ruleRepository, riskRepository, riskService);
    }

    private RiskRule rule(MeasureType type, ComparisonOperator op, double threshold) {
        RiskRule rule = new RiskRule();
        rule.setId(10L);
        rule.setName("Heatwave rule");
        rule.setRiskType(RiskType.HEATWAVE);
        rule.setMeasureType(type);
        rule.setOperator(op);
        rule.setThreshold(threshold);
        rule.setLevel(RiskLevel.HIGH);
        rule.setActive(true);
        rule.setCityId(1L);
        return rule;
    }

    private MeasurementCreatedEvent event(MeasureType type, double value) {
        return new MeasurementCreatedEvent(100L, 5L, 1L, type, value, LocalDateTime.of(2026, 12, 9, 12, 0));
    }

    @Test
    void createsAnActiveRiskWhenTheThresholdIsExceeded() {
        when(ruleRepository.findByCityIdAndActive(1L, true))
                .thenReturn(List.of(rule(MeasureType.TEMPERATURE, ComparisonOperator.GREATER_THAN, 40)));
        when(riskRepository.existsByRuleIdAndStationIdAndStatus(10L, 5L, RiskStatus.ACTIVE)).thenReturn(false);

        service.evaluate(event(MeasureType.TEMPERATURE, 45));

        ArgumentCaptor<Risk> captor = ArgumentCaptor.forClass(Risk.class);
        verify(riskService).saveAndPublish(captor.capture());
        Risk risk = captor.getValue();
        assertEquals(RiskStatus.ACTIVE, risk.getStatus());
        assertEquals(RiskType.HEATWAVE, risk.getRiskType());
        assertEquals(RiskLevel.HIGH, risk.getLevel());
        assertEquals(1L, risk.getCityId());
        assertEquals(5L, risk.getStationId());
        assertEquals(10L, risk.getRuleId());
        assertEquals(45.0, risk.getMeasuredValue());
    }

    @Test
    void doesNothingWhenTheValueIsBelowTheThreshold() {
        when(ruleRepository.findByCityIdAndActive(1L, true))
                .thenReturn(List.of(rule(MeasureType.TEMPERATURE, ComparisonOperator.GREATER_THAN, 40)));

        service.evaluate(event(MeasureType.TEMPERATURE, 40));

        verify(riskService, never()).saveAndPublish(any());
    }

    @Test
    void ignoresRulesOfAnotherMeasureType() {
        when(ruleRepository.findByCityIdAndActive(1L, true))
                .thenReturn(List.of(rule(MeasureType.TEMPERATURE, ComparisonOperator.GREATER_THAN, 40)));

        service.evaluate(event(MeasureType.HUMIDITY, 99));

        verify(riskService, never()).saveAndPublish(any());
    }

    @Test
    void doesNotCreateADuplicateWhileARiskIsStillActive() {
        when(ruleRepository.findByCityIdAndActive(1L, true))
                .thenReturn(List.of(rule(MeasureType.TEMPERATURE, ComparisonOperator.GREATER_THAN, 40)));
        when(riskRepository.existsByRuleIdAndStationIdAndStatus(10L, 5L, RiskStatus.ACTIVE)).thenReturn(true);

        service.evaluate(event(MeasureType.TEMPERATURE, 50));

        verify(riskService, never()).saveAndPublish(any());
    }

    @Test
    void lessOrEqualOperatorIncludesTheThreshold() {
        when(ruleRepository.findByCityIdAndActive(1L, true))
                .thenReturn(List.of(rule(MeasureType.TEMPERATURE, ComparisonOperator.LESS_OR_EQUAL, 0)));
        when(riskRepository.existsByRuleIdAndStationIdAndStatus(10L, 5L, RiskStatus.ACTIVE)).thenReturn(false);

        service.evaluate(event(MeasureType.TEMPERATURE, 0));

        verify(riskService).saveAndPublish(any(Risk.class));
    }
}
