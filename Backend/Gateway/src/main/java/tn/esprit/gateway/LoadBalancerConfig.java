package tn.esprit.gateway;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

@Configuration
@LoadBalancerClient(name = "station-service", configuration = StationRandomLoadBalancerConfig.class)
public class LoadBalancerConfig {
}