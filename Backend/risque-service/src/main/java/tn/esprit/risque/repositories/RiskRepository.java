package tn.esprit.risque.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.risque.entities.Risk;
import tn.esprit.risque.entities.RiskStatus;

import java.util.List;

public interface RiskRepository extends JpaRepository<Risk, Long> {

    List<Risk> findByCityId(Long cityId);

    List<Risk> findByStatus(RiskStatus status);

    List<Risk> findByCityIdAndStatus(Long cityId, RiskStatus status);

    boolean existsByRuleId(Long ruleId);

    boolean existsByRuleIdAndStationIdAndStatus(Long ruleId, Long stationId, RiskStatus status);
}
