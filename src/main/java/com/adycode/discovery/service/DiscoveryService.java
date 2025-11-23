package com.adycode.discovery.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.adycode.discovery.config.DiscoveryProperties;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service Discovery Service
 * Manages service discovery operations and caching
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiscoveryService {
    private final DiscoveryClient discoveryClient;
    private final DiscoveryProperties properties;
    
    // Cache for service instances
    private final Map<String, List<ServiceInstance>> serviceCache = new ConcurrentHashMap<>();
    
    // Statistics
    private final Map<String, Integer> serviceCallCount = new ConcurrentHashMap<>();

    /**
     * Get all available services
     */
    @CircuitBreaker(name = "discoveryService", fallbackMethod = "getServicesFallback")
    @Retry(name = "discoveryService")
    public List<String> getServices() {
        log.debug("Fetching all services");
        List<String> services = discoveryClient.getServices();
        log.info("Discovered {} services", services.size());
        return services;
    }

    /**
     * Get instances of a specific service
     */
    @CircuitBreaker(name = "discoveryService", fallbackMethod = "getInstancesFallback")
    @Retry(name = "discoveryService")
    public List<ServiceInstance> getInstances(String serviceName) {
        log.debug("Fetching instances for service: {}", serviceName);
        
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        
        // Update cache
        if (!instances.isEmpty()) {
            serviceCache.put(serviceName, instances);
        }
        
        // Update statistics
        serviceCallCount.merge(serviceName, 1, Integer::sum);
        
        log.info("Found {} instances for service: {}", instances.size(), serviceName);
        return instances;
    }

    /**
     * Get service from cache
     */
    public List<ServiceInstance> getCachedInstances(String serviceName) {
        return serviceCache.getOrDefault(serviceName, List.of());
    }

    /**
     * Get service statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalServices", serviceCache.size());
        stats.put("totalCalls", serviceCallCount.values().stream().mapToInt(Integer::intValue).sum());
        stats.put("callsByService", serviceCallCount);
        stats.put("cachedServices", serviceCache.keySet());
        return stats;
    }

    /**
     * Clear cache
     */
    public void clearCache() {
        log.info("Clearing service cache");
        serviceCache.clear();
    }

    /**
     * Refresh cache periodically
     */
    @Scheduled(fixedDelayString = "${discovery.refresh-interval:30000}")
    public void refreshCache() {
        if (!properties.isEnabled()) {
            return;
        }

        log.debug("Refreshing service cache");
        
        List<String> services = getServices();
        services.forEach(serviceName -> {
            try {
                getInstances(serviceName);
            } catch (Exception e) {
                log.warn("Failed to refresh instances for service: {}", serviceName, e);
            }
        });
        
        log.info("Service cache refreshed. Total services: {}", serviceCache.size());
    }

    /**
     * Fallback for getServices
     */
    private List<String> getServicesFallback(Exception e) {
        log.error("Failed to fetch services, using cached data", e);
        return List.copyOf(serviceCache.keySet());
    }

    /**
     * Fallback for getInstances
     */
    private List<ServiceInstance> getInstancesFallback(String serviceName, Exception e) {
        log.error("Failed to fetch instances for {}, using cached data", serviceName, e);
        return getCachedInstances(serviceName);
    }
}
