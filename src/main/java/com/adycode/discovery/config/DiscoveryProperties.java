package com.adycode.discovery.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Discovery Service Configuration Properties
 * Maps to application.yml and ConfigMap values
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "discovery")
public class DiscoveryProperties {
    /**
     * Enable/disable service discovery features
     */
    private boolean enabled = true;

    /**
     * Kubernetes namespace to monitor
     */
    private String namespace = "default";

    /**
     * Service labels for discovery filtering
     */
    private Map<String, String> serviceLabels = new HashMap<>();

    /**
     * Discovery refresh interval in seconds
     */
    private int refreshInterval = 30;

    /**
     * Health check configuration
     */
    private HealthCheck healthCheck = new HealthCheck();

    /**
     * Load balancer configuration
     */
    private LoadBalancer loadBalancer = new LoadBalancer();

    @Data
    public static class HealthCheck {
        private boolean enabled = true;
        private int interval = 10;
        private int timeout = 3;
        private String path = "/actuator/health";
    }

    @Data
    public static class LoadBalancer {
        private boolean enabled = true;
        private String strategy = "ROUND_ROBIN"; // ROUND_ROBIN, RANDOM, LEAST_CONN
        private int maxRetries = 3;
    }
}
