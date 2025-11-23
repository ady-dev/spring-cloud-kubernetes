package com.adycode.discovery.metrics;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;

/**
 * Discovery Service Metrics
 * Custom metrics for monitoring service discovery operations
 */
@Slf4j
@Component
public class DiscoveryMetrics {
    private final MeterRegistry meterRegistry;
    private final ConcurrentMap<String, Counter> serviceCallCounters = new ConcurrentHashMap<>();
    private final Timer discoveryTimer;

    public DiscoveryMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Create discovery operation timer
        this.discoveryTimer = Timer.builder("discovery.operation.time")
            .description("Time taken for discovery operations")
            .tag("type", "discovery")
            .register(meterRegistry);
    }

    /**
     * Record service discovery call
     */
    public void recordServiceCall(String serviceName) {
        getOrCreateCounter(serviceName).increment();
    }

    /**
     * Record discovery operation time
     */
    public void recordDiscoveryTime(Runnable operation) {
        discoveryTimer.record(operation);
    }

    /**
     * Get or create counter for service
     */
    private Counter getOrCreateCounter(String serviceName) {
        return serviceCallCounters.computeIfAbsent(serviceName, name ->
            Counter.builder("discovery.service.calls")
                .description("Number of calls to discover service")
                .tag("service", name)
                .register(meterRegistry)
        );
    }

    /**
     * Record service discovery error
     */
    public void recordError(String serviceName, String errorType) {
        Counter.builder("discovery.errors")
            .description("Number of discovery errors")
            .tag("service", serviceName)
            .tag("error", errorType)
            .register(meterRegistry)
            .increment();
    }
}
