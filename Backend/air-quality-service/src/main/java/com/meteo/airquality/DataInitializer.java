package com.meteo.airquality;

import com.meteo.airquality.entity.AirQualityMeasurement;
import com.meteo.airquality.entity.Pollutant;
import com.meteo.airquality.repository.AirQualityMeasurementRepository;
import com.meteo.airquality.repository.PollutantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Quelques donnees de depart (base H2 en memoire, videe a chaque redemarrage). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PollutantRepository pollutants;
    private final AirQualityMeasurementRepository measurements;

    public DataInitializer(PollutantRepository pollutants, AirQualityMeasurementRepository measurements) {
        this.pollutants = pollutants;
        this.measurements = measurements;
    }

    @Override
    public void run(String... args) {
        if (pollutants.count() == 0) {
            pollutants.save(new Pollutant("PM2.5", "Particules fines", "ug/m3", 25, "Particules de diametre < 2,5 um"));
            pollutants.save(new Pollutant("PM10", "Particules", "ug/m3", 50, "Particules de diametre < 10 um"));
            pollutants.save(new Pollutant("NO2", "Dioxyde d'azote", "ug/m3", 200, "Emis surtout par le trafic routier"));
            pollutants.save(new Pollutant("O3", "Ozone", "ug/m3", 180, "Polluant secondaire, pic en ete"));
        }
        if (measurements.count() == 0) {
            measurements.save(new AirQualityMeasurement("Tunis", 72, 21.5, 40.2, 35.0, 60.1));
            measurements.save(new AirQualityMeasurement("Sfax", 135, 48.0, 90.3, 52.4, 70.0));
            measurements.save(new AirQualityMeasurement("Bizerte", 38, 9.2, 18.7, 12.3, 55.6));
        }
    }
}
