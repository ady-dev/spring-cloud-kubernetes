package com.adycode.discovery.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.actuate.endpoint.web.ExposableWebEndpoint;
import org.springframework.boot.actuate.endpoint.web.WebEndpointsSupplier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

/**
 * Actuator Explorer Controller
 * Shows all available actuator endpoints
 */
@Controller
@RequestMapping("/actuator-explorer")
@RequiredArgsConstructor
public class ActuatorExplorerController {
    private final WebEndpointsSupplier webEndpointsSupplier;

    @GetMapping
    public String explorer(Model model) {
        // Get all exposed web endpoints
        List<String> endpoints = webEndpointsSupplier.getEndpoints().stream()
            .map(ExposableWebEndpoint::getEndpointId)
            .map(id -> id.toString())
            .sorted()
            .collect(Collectors.toList());
        
        model.addAttribute("endpoints", endpoints);
        model.addAttribute("totalEndpoints", endpoints.size());
        
        return "actuator-explorer";
    }
}
