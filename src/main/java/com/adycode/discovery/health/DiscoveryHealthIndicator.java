package com.adycode.discovery.health;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Custom Health Indicator for Service Discovery
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DiscoveryHealthIndicator implements HealthIndicator {

    private final DiscoveryClient discoveryClient;

    @Override
    public Health health() {
        try {
            List<String> services = discoveryClient.getServices();
            
            if (services.isEmpty()) {
                return Health.up()
                    .withDetail("status", "No services discovered yet")
                    .withDetail("serviceCount", 0)
                    .build();
            }

            Map<String, Object> details = new HashMap<>();
            details.put("serviceCount", services.size());
            details.put("services", services);
            details.put("description", discoveryClient.description());

            return Health.up()
                .withDetails(details)
                .build();

        } catch (Exception e) {
            log.error("Health check failed", e);
            return Health.down()
                .withDetail("error", e.getMessage())
                .build();
        }
    }
    
}
