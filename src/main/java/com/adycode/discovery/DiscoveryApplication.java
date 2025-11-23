package com.adycode.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Discovery Service - Kubernetes Service Discovery & Configuration Hub
 * 
 * Features:
 * - Service Discovery via Kubernetes API
 * - Configuration Management via ConfigMap/Secrets
 * - Health Monitoring
 * - Metrics Collection
 * 
 * @author AdyCode
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class DiscoveryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiscoveryApplication.class, args);
	}

}
