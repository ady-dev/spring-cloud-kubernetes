package com.adycode.discovery.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.adycode.discovery.health.ServiceInstanceHealthChecker;
import com.adycode.discovery.service.DiscoveryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Statistics Controller
 * Provides statistics and monitoring information
 */
@Slf4j
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {
    private final DiscoveryService discoveryService;
    private final ServiceInstanceHealthChecker healthChecker;

    /**
     * Get overall statistics
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Discovery statistics
        stats.put("discovery", discoveryService.getStatistics());
        
        // Health statistics
        Map<String, Boolean> healthStatus = healthChecker.getHealthStatus();
        long healthyCount = healthStatus.values().stream().filter(v -> v).count();
        long unhealthyCount = healthStatus.size() - healthyCount;
        
        Map<String, Object> healthStats = new HashMap<>();
        healthStats.put("totalInstances", healthStatus.size());
        healthStats.put("healthyInstances", healthyCount);
        healthStats.put("unhealthyInstances", unhealthyCount);
        healthStats.put("healthPercentage", 
            healthStatus.isEmpty() ? 0 : (healthyCount * 100.0 / healthStatus.size()));
        
        stats.put("health", healthStats);
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Get statistics for specific service
     */
    @GetMapping("/services/{serviceName}")
    public ResponseEntity<Map<String, Object>> getServiceStatistics(
            @PathVariable String serviceName) {
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("serviceName", serviceName);
        
        // Instance count
        var instances = discoveryService.getCachedInstances(serviceName);
        stats.put("instanceCount", instances.size());
        
        // Health status
        Map<String, Boolean> healthStatus = healthChecker.getHealthStatusForService(serviceName);
        stats.put("healthStatus", healthStatus);
        
        long healthyCount = healthStatus.values().stream().filter(v -> v).count();
        stats.put("healthyInstances", healthyCount);
        stats.put("unhealthyInstances", healthStatus.size() - healthyCount);
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Clear cache
     */
    @PostMapping("/cache/clear")
    public ResponseEntity<Map<String, String>> clearCache() {
        discoveryService.clearCache();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Cache cleared successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh cache manually
     */
    @PostMapping("/cache/refresh")
    public ResponseEntity<Map<String, String>> refreshCache() {
        discoveryService.refreshCache();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Cache refreshed successfully");
        
        return ResponseEntity.ok(response);
    }
}
