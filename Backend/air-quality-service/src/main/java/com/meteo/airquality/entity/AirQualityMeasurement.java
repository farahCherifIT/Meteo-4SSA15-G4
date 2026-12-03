package com.meteo.airquality.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

/**
 * CRUD 1 : une mesure de la qualite de l'air dans une ville.
 * aqi = Air Quality Index (0 = air pur, 500 = tres dangereux).
 */
@Entity
@Table(name = "air_quality_measurement")
public class AirQualityMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String city;

    @Min(0)
    private int aqi;

    private double pm25;   // particules fines PM2.5 (ug/m3)
    private double pm10;   // particules PM10 (ug/m3)
    private double no2;    // dioxyde d'azote (ug/m3)
    private double o3;     // ozone (ug/m3)

    @Enumerated(EnumType.STRING)
    private AirQualityLevel level;

    private LocalDateTime measuredAt;

    public AirQualityMeasurement() {
    }

    public AirQualityMeasurement(String city, int aqi, double pm25, double pm10, double no2, double o3) {
        this.city = city;
        this.aqi = aqi;
        this.pm25 = pm25;
        this.pm10 = pm10;
        this.no2 = no2;
        this.o3 = o3;
    }

    /** Le niveau et la date sont calcules automatiquement avant chaque enregistrement. */
    @PrePersist
    @PreUpdate
    void beforeSave() {
        level = AirQualityLevel.fromAqi(aqi);
        if (measuredAt == null) {
            measuredAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getAqi() { return aqi; }
    public void setAqi(int aqi) { this.aqi = aqi; }
    public double getPm25() { return pm25; }
    public void setPm25(double pm25) { this.pm25 = pm25; }
    public double getPm10() { return pm10; }
    public void setPm10(double pm10) { this.pm10 = pm10; }
    public double getNo2() { return no2; }
    public void setNo2(double no2) { this.no2 = no2; }
    public double getO3() { return o3; }
    public void setO3(double o3) { this.o3 = o3; }
    public AirQualityLevel getLevel() { return level; }
    public void setLevel(AirQualityLevel level) { this.level = level; }
    public LocalDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDateTime measuredAt) { this.measuredAt = measuredAt; }
}
