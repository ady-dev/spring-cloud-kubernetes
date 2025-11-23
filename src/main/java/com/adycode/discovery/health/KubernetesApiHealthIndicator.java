package com.adycode.discovery.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import lombok.extern.slf4j.Slf4j;

/**
 * Kubernetes API Health Indicator
 * Checks connectivity to Kubernetes API Server
 * 
 * Only active when:
 * 1. Profile is 'kubernetes'
 * 2. ApiClient bean exists
 * 3. Property management.health.kubernetes.enabled=true
 */
@Slf4j
@Component
@Profile("kubernetes")
@ConditionalOnBean(ApiClient.class)
@ConditionalOnProperty(
    value = "management.health.kubernetes.enabled", 
    havingValue = "true", 
    matchIfMissing = false
)
public class KubernetesApiHealthIndicator implements HealthIndicator {
    private final ApiClient apiClient;
    private final CoreV1Api coreV1Api;

    public KubernetesApiHealthIndicator(ApiClient apiClient) {
        this.apiClient = apiClient;
        if (apiClient != null) {
            this.coreV1Api = new CoreV1Api(apiClient);
        } else {
            this.coreV1Api = null;
        }
    }

    @Override
    public Health health() {
        if (coreV1Api == null || apiClient == null) {
            return Health.unknown()
                .withDetail("reason", "Kubernetes API client not initialized")
                .build();
        }

        try {
            // Simple check: list namespaces with no arguments
            coreV1Api.listNamespace();
            return Health.up()
                .withDetail("apiServer", apiClient.getBasePath())
                .withDetail("status", "Connected")
                .withDetail("namespacesAccessible", true)
                .build();
        } catch (RuntimeException e) {
            log.error("Kubernetes API health check failed with unexpected error", e);
            return Health.down()
                .withDetail("error", e.getMessage())
                .withDetail("type", e.getClass().getSimpleName())
                .build();
        }
    }
}
