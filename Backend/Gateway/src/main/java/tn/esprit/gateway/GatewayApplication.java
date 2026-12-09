package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Station", r -> r.path("/stations/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://station-service"))
                .route("AirQuality", r -> r.path("/api/air-quality/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://air-quality-service"))
                .route("User", r -> r.path("/users/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://user-service"))
                .route("Forecast", r -> r.path("/forecasts/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://forecast-service"))
                .route("Measurement", r -> r.path("/measurements/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://measurement-service"))
                .route("Notification", r -> r.path("/notifications/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://notification-service"))
                .route("Risque", r -> r.path("/risque/**")
                        .filters(f -> f.preserveHostHeader())
                        .uri("lb://risque-service"))
                .build();
    }

}
