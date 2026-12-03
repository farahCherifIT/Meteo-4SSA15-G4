package com.meteo.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient   // Partie 1 : la Gateway est un client Eureka
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    /*
     * Partie 2 - Methode 1 (configuration statique, sans Eureka) : exemple.
     * Laisse en commentaire car la route dynamique (lb://) est dans application.yml.
     *
     * @Bean
     * public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
     *     return builder.routes()
     *         .route("AIR-QUALITY-STATIC", r -> r.path("/api/air-quality/**")
     *                 .uri("http://localhost:8087"))
     *         .build();
     * }
     */
}
