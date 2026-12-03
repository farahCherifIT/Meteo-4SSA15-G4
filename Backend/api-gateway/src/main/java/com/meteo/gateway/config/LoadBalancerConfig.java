package com.meteo.gateway.config;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Configuration;

/**
 * Partie 3 - question 3 : appliquer l'algorithme Random UNIQUEMENT au service air-quality-service.
 * Les autres services gardent l'algorithme par defaut (Round Robin).
 */
@Configuration
@LoadBalancerClient(name = "air-quality-service", configuration = RandomLoadBalancerConfig.class)
public class LoadBalancerConfig {
}
