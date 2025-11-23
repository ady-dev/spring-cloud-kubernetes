package com.adycode.discovery.event;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Discovery Event Listener
 * Handles service discovery events
 */
@Slf4j
@Component
public class DiscoveryEventListener {
    /**
     * Handle service discovery events
     */
    @Async
    @EventListener
    public void handleDiscoveryEvent(ServiceDiscoveryEvent event) {
        log.info("Received discovery event: {} - {}", 
            event.getEventType(), event.getMessage());

        switch (event.getEventType()) {
            case SERVICE_REGISTERED:
                handleServiceRegistered(event);
                break;
            case SERVICE_DEREGISTERED:
                handleServiceDeregistered(event);
                break;
            case INSTANCE_ADDED:
                handleInstanceAdded(event);
                break;
            case INSTANCE_REMOVED:
                handleInstanceRemoved(event);
                break;
            case HEALTH_STATUS_CHANGED:
                handleHealthStatusChanged(event);
                break;
        }
    }

    private void handleServiceRegistered(ServiceDiscoveryEvent event) {
        log.info("New service registered: {}", event.getServiceName());
        // Add custom logic here (e.g., notification, logging to external system)
    }

    private void handleServiceDeregistered(ServiceDiscoveryEvent event) {
        log.warn("Service deregistered: {}", event.getServiceName());
        // Add custom logic here
    }

    private void handleInstanceAdded(ServiceDiscoveryEvent event) {
        log.info("New instance added for service: {} - Instance: {}", 
            event.getServiceName(), event.getInstanceId());
    }

    private void handleInstanceRemoved(ServiceDiscoveryEvent event) {
        log.warn("Instance removed from service: {} - Instance: {}", 
            event.getServiceName(), event.getInstanceId());
    }

    private void handleHealthStatusChanged(ServiceDiscoveryEvent event) {
        log.info("Health status changed for service: {}", event.getServiceName());
    }
}
