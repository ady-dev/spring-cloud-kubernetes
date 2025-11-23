package com.adycode.discovery.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.adycode.discovery.service.DiscoveryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Dashboard Controller
 * Provides Web UI for service discovery visualization
 */
@Slf4j
@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DiscoveryService discoveryService;

    /**
     * Main dashboard page
     */
    @GetMapping
    public String dashboard(Model model) {
        try {
            // Get all services
            List<String> services = discoveryService.getServices();
            
            // Get statistics
            Map<String, Object> stats = discoveryService.getStatistics();
            
            // Build service summary
            List<Map<String, Object>> serviceSummary = services.stream()
                .map(serviceName -> {
                    List<ServiceInstance> instances = discoveryService.getInstances(serviceName);
                    Map<String, Object> summary = new HashMap<>();
                    summary.put("name", serviceName);
                    summary.put("instanceCount", instances.size());
                    summary.put("status", instances.isEmpty() ? "DOWN" : "UP");
                    return summary;
                })
                .collect(Collectors.toList());
            
            model.addAttribute("services", serviceSummary);
            model.addAttribute("totalServices", services.size());
            model.addAttribute("stats", stats);
            model.addAttribute("timestamp", new Date());
            
        } catch (Exception e) {
            log.error("Error loading dashboard", e);
            model.addAttribute("error", "Failed to load service information: " + e.getMessage());
        }
        
        return "dashboard";
    }

    /**
     * Service detail page
     */
    @GetMapping("/service/{serviceName}")
    public String serviceDetail(@PathVariable String serviceName, Model model) {
        try {
            List<ServiceInstance> instances = discoveryService.getInstances(serviceName);
            
            List<Map<String, Object>> instanceDetails = instances.stream()
                .map(instance -> {
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("instanceId", instance.getInstanceId());
                    detail.put("host", instance.getHost());
                    detail.put("port", instance.getPort());
                    detail.put("uri", instance.getUri().toString());
                    detail.put("secure", instance.isSecure());
                    detail.put("metadata", instance.getMetadata());
                    detail.put("scheme", instance.getScheme());
                    return detail;
                })
                .collect(Collectors.toList());
            
            model.addAttribute("serviceName", serviceName);
            model.addAttribute("instances", instanceDetails);
            model.addAttribute("instanceCount", instances.size());
            model.addAttribute("timestamp", new Date());
            
        } catch (Exception e) {
            log.error("Error loading service details for: {}", serviceName, e);
            model.addAttribute("error", "Failed to load service details: " + e.getMessage());
        }
        
        return "service-detail";
    }

    /**
     * About page
     */
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("appName", "Discovery Service");
        model.addAttribute("version", "1.0.0");
        model.addAttribute("description", "Kubernetes Service Discovery and Configuration Hub");
        return "about";
    }
}
