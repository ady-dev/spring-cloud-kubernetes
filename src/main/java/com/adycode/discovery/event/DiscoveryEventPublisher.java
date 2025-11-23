package com.adycode.discovery.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service Discovery Event Publisher
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DiscoveryEventPublisher {
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Publish service discovery event
     */
    public void publishEvent(ServiceDiscoveryEvent event) {
        log.info("Publishing discovery event: {} for service: {}", 
            event.getEventType(), event.getServiceName());
        eventPublisher.publishEvent(event);
    }

    /**
     * Publish service registered event
     */
    public void publishServiceRegistered(String serviceName) {
        ServiceDiscoveryEvent event = ServiceDiscoveryEvent.builder()
            .eventType(ServiceDiscoveryEvent.EventType.SERVICE_REGISTERED)
            .serviceName(serviceName)
            .timestamp(java.time.LocalDateTime.now())
            .message("Service registered: " + serviceName)
            .build();
        
        publishEvent(event);
    }

    /**
     * Publish service deregistered event
     */
    public void publishServiceDeregistered(String serviceName) {
        ServiceDiscoveryEvent event = ServiceDiscoveryEvent.builder()
            .eventType(ServiceDiscoveryEvent.EventType.SERVICE_DEREGISTERED)
            .serviceName(serviceName)
            .timestamp(java.time.LocalDateTime.now())
            .message("Service deregistered: " + serviceName)
            .build();
        
        publishEvent(event);
    }
}
