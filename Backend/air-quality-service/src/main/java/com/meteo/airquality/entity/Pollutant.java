package com.meteo.airquality.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * CRUD 2 : un polluant surveille (PM2.5, PM10, NO2, O3...) avec son seuil d'alerte.
 */
@Entity
@Table(name = "pollutant")
public class Pollutant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String code;          // ex : PM2.5

    @NotBlank
    private String name;          // ex : Particules fines

    private String unit;          // ex : ug/m3

    @PositiveOrZero
    private double alertThreshold; // seuil au-dela duquel une alerte est levee

    private String description;

    public Pollutant() {
    }

    public Pollutant(String code, String name, String unit, double alertThreshold, String description) {
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.alertThreshold = alertThreshold;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getAlertThreshold() { return alertThreshold; }
    public void setAlertThreshold(double alertThreshold) { this.alertThreshold = alertThreshold; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
