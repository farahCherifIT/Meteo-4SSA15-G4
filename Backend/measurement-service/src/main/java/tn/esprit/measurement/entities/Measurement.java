package tn.esprit.measurement.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "measurements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Measurement {

    @Id
    private Long id;

    // Reference to Station and City (station-service)
    @Indexed
    private Long stationId;
    @Indexed
    private Long cityId;

    private Instant timestamp;
    private Double temperature;
    private Double humidity;
    private Double pressure;
    private Double windSpeed;
    private Integer windDirection;
    private Double rainfall;
    private MeasurementSource source;
    private Instant createdAt;
}
