package com.meteo.airquality;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient   // TP Eureka : le service devient client Eureka (facultatif mais explicite)
public class AirQualityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AirQualityServiceApplication.class, args);
    }
}
