package com.adycode.discovery.event;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cloud.client.ServiceInstance;

import lombok.Builder;
import lombok.Data;

/**
 * Service Discovery Event
 */
@Data
@Builder
public class ServiceDiscoveryEvent {
    public enum EventType {
        SERVICE_REGISTERED,
        SERVICE_DEREGISTERED,
        INSTANCE_ADDED,
        INSTANCE_REMOVED,
        HEALTH_STATUS_CHANGED
    }

    private EventType eventType;
    private String serviceName;
    private String instanceId;
    private List<ServiceInstance> instances;
    private LocalDateTime timestamp;
    private String message;
}
