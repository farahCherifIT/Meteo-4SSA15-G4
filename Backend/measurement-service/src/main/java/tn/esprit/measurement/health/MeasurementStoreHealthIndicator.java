package tn.esprit.measurement.health;

import org.bson.Document;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class MeasurementStoreHealthIndicator implements HealthIndicator {

    private final MongoTemplate mongoTemplate;

    public MeasurementStoreHealthIndicator(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Health health() {
        try {
            mongoTemplate.getDb().runCommand(new Document("ping", 1));
            return Health.up()
                    .withDetail("store", "MongoDB reachable")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("store", "MongoDB unreachable")
                    .withDetail("error", e.getClass().getSimpleName())
                    .build();
        }
    }
}