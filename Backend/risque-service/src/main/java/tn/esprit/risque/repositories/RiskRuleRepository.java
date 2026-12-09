package tn.esprit.risque.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.risque.entities.RiskRule;

import java.util.List;

public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {

    List<RiskRule> findByCityId(Long cityId);

    List<RiskRule> findByActive(Boolean active);

    List<RiskRule> findByCityIdAndActive(Long cityId, Boolean active);
}
