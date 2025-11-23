package com.adycode.discovery.health;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.adycode.discovery.service.DiscoveryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service Instance Health Checker
 * Periodically checks health of discovered service instances
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceInstanceHealthChecker {
    private final DiscoveryService discoveryService;
    private final RestTemplate restTemplate;

    // Store health status of each instance
    private final Map<String, Boolean> instanceHealthStatus = new ConcurrentHashMap<>();

    /**
     * Check health of all service instances every 30 seconds
     */
    @Scheduled(fixedDelay = 30000, initialDelay = 10000)
    public void checkServiceHealth() {
        log.debug("Starting health check for all service instances");

        List<String> services = discoveryService.getServices();
        
        services.forEach(serviceName -> {
            List<ServiceInstance> instances = discoveryService.getInstances(serviceName);
            
            instances.forEach(instance -> {
                String instanceKey = serviceName + ":" + instance.getInstanceId();
                boolean isHealthy = checkInstanceHealth(instance);
                
                instanceHealthStatus.put(instanceKey, isHealthy);
                
                if (!isHealthy) {
                    log.warn("Service instance {} is unhealthy", instanceKey);
                }
            });
        });

        log.debug("Health check completed. Healthy instances: {}/{}",
            instanceHealthStatus.values().stream().filter(v -> v).count(),
            instanceHealthStatus.size());
    }

    /**
     * Check individual instance health
     */
    private boolean checkInstanceHealth(ServiceInstance instance) {
        try {
            String healthUrl = instance.getUri() + "/actuator/health";
            
            var response = restTemplate.getForEntity(healthUrl, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> body = response.getBody();
                return body != null && "UP".equals(body.get("status"));
            }
            
            return false;
            
        } catch (Exception e) {
            log.debug("Health check failed for {}: {}", 
                instance.getInstanceId(), e.getMessage());
            return false;
        }
    }

    /**
     * Get health status of all instances
     */
    public Map<String, Boolean> getHealthStatus() {
        return new HashMap<>(instanceHealthStatus);
    }

    /**
     * Get health status for specific service
     */
    public Map<String, Boolean> getHealthStatusForService(String serviceName) {
        return instanceHealthStatus.entrySet().stream()
            .filter(entry -> entry.getKey().startsWith(serviceName + ":"))
            .collect(HashMap::new, 
                (map, entry) -> map.put(entry.getKey(), entry.getValue()),
                HashMap::putAll);
    }
}
