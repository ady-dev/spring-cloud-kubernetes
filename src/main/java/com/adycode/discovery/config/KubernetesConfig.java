package com.adycode.discovery.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.util.Config;
import lombok.extern.slf4j.Slf4j;

/**
 * Kubernetes Configuration
 * Configures Kubernetes client and service discovery components
 */
@Slf4j
@Configuration
public class KubernetesConfig {
    /**
     * Kubernetes API Client
     * Only created when running in kubernetes profile
     */
    @Bean
    @Profile("kubernetes")
    @ConditionalOnProperty(
        value = "spring.cloud.kubernetes.enabled", 
        havingValue = "true",
        matchIfMissing = true
    )
    public ApiClient kubernetesApiClient() {
        try {
            ApiClient client = Config.defaultClient();
            client.setHttpClient(
                client.getHttpClient()
                    .newBuilder()
                    .readTimeout(java.time.Duration.ofSeconds(30))
                    .build()
            );
            log.info("✅ Kubernetes API Client initialized successfully");
            return client;
        } catch (Exception e) {
            log.warn("⚠️ Failed to initialize Kubernetes API Client: {}", e.getMessage());
            log.warn("This is normal if not running in Kubernetes cluster");
            return null;
        }
    }

    /**
     * Load Balanced RestTemplate
     */
    @Bean
    @LoadBalanced
    public RestTemplate loadBalancedRestTemplate() {
        return new RestTemplate();
    }

    /**
     * Regular RestTemplate (without load balancing)
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * Load Balanced WebClient
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Regular WebClient Builder
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
