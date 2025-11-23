package com.adycode.discovery.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service Discovery Controller
 * Provides REST endpoints for service discovery operations
 */
@Slf4j
@RestController
@RequestMapping("/api/discovery")
@RequiredArgsConstructor
public class DiscoveryController {
    private final DiscoveryClient discoveryClient;

    /**
     * Get all registered services
     */
    @GetMapping("/services")
    @Timed(value = "discovery.services", description = "Time taken to fetch all services")
    public ResponseEntity<Map<String, Object>> getAllServices() {
        log.info("Fetching all registered services");
        
        List<String> services = discoveryClient.getServices();
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalServices", services.size());
        response.put("services", services);
        
        log.info("Found {} services", services.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Get instances of a specific service
     */
    @GetMapping("/services/{serviceName}")
    @Timed(value = "discovery.service.instances", description = "Time taken to fetch service instances")
    public ResponseEntity<Map<String, Object>> getServiceInstances(
            @PathVariable String serviceName) {
        
        log.info("Fetching instances for service: {}", serviceName);
        
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        
        Map<String, Object> response = new HashMap<>();
        response.put("serviceName", serviceName);
        response.put("instanceCount", instances.size());
        response.put("instances", instances.stream().map(this::mapInstance).toList());
        
        log.info("Found {} instances for service: {}", instances.size(), serviceName);
        return ResponseEntity.ok(response);
    }

    /**
     * Get detailed information about a service
     */
    @GetMapping("/services/{serviceName}/details")
    public ResponseEntity<Map<String, Object>> getServiceDetails(
            @PathVariable String serviceName) {
        
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        
        if (instances.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("serviceName", serviceName);
        response.put("totalInstances", instances.size());
        response.put("instances", instances.stream()
            .map(this::mapInstanceDetail)
            .toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("discoveryClient", discoveryClient.description());
        return ResponseEntity.ok(health);
    }

    /**
     * Map ServiceInstance to simple representation
     */
    private Map<String, Object> mapInstance(ServiceInstance instance) {
        Map<String, Object> map = new HashMap<>();
        map.put("instanceId", instance.getInstanceId());
        map.put("host", instance.getHost());
        map.put("port", instance.getPort());
        map.put("uri", instance.getUri().toString());
        map.put("secure", instance.isSecure());
        return map;
    }

    /**
     * Map ServiceInstance to detailed representation
     */
    private Map<String, Object> mapInstanceDetail(ServiceInstance instance) {
        Map<String, Object> map = mapInstance(instance);
        map.put("metadata", instance.getMetadata());
        map.put("scheme", instance.getScheme());
        map.put("serviceId", instance.getServiceId());
        return map;
    }
}
