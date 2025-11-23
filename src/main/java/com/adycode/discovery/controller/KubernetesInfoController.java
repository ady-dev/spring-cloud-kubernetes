package com.adycode.discovery.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import lombok.extern.slf4j.Slf4j;

/**
 * Kubernetes Information Controller
 * Provides direct access to Kubernetes API information
 */
@Slf4j
@RestController
@RequestMapping("/api/k8s")
@Profile("kubernetes")
public class KubernetesInfoController {
  private static final String COUNT = "count";
  private final ApiClient apiClient;

  @Autowired
  public KubernetesInfoController(ApiClient apiClient) {
    this.apiClient = apiClient;
  }

  /**
   * Get all namespaces
   */
  @GetMapping("/namespaces")
  public ResponseEntity<Map<String, Object>> getNamespaces() {
    try {
      var api = new CoreV1Api(apiClient);
      var namespaces = api.listNamespace().execute();
      List<String> namespaceNames = namespaces.getItems().stream()
        .map(ns -> ns.getMetadata().getName())
        .toList();
      Map<String, Object> response = new HashMap<>();
      response.put(COUNT, namespaceNames.size());
      response.put("namespaces", namespaceNames);
      return ResponseEntity.ok(response);
    } catch (ApiException e) {
      log.error("Failed to fetch namespaces", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get all services in a namespace
   */
  @GetMapping("/namespaces/{namespace}/services")
  public ResponseEntity<Map<String, Object>> getServicesInNamespace(@PathVariable String namespace) {
    try {
      var api = new CoreV1Api(apiClient);
      var services = api.listNamespacedService(namespace).execute();
      List<Map<String, Object>> serviceList = services.getItems().stream()
        .map(KubernetesInfoController::mapService)
        .toList();
      Map<String, Object> response = new HashMap<>();
      response.put("namespace", namespace);
      response.put(COUNT, serviceList.size());
      response.put("services", serviceList);
      return ResponseEntity.ok(response);
    } catch (ApiException e) {
      log.error("Failed to fetch services for namespace: {}", namespace, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get pods in a namespace
   */
  @GetMapping("/namespaces/{namespace}/pods")
  public ResponseEntity<Map<String, Object>> getPodsInNamespace(
    @PathVariable String namespace,
    @RequestParam(required = false) String labelSelector) {
    try {
      var api = new CoreV1Api(apiClient);
      var pods = api.listNamespacedPod(namespace).execute();
      List<Map<String, Object>> podList = pods.getItems().stream()
        .map((io.kubernetes.client.openapi.models.V1Pod pod) -> {
          Map<String, Object> podInfo = new HashMap<>();
          podInfo.put("name", pod.getMetadata().getName());
          podInfo.put("status", pod.getStatus().getPhase());
          podInfo.put("podIP", pod.getStatus().getPodIP());
          podInfo.put("hostIP", pod.getStatus().getHostIP());
          podInfo.put("startTime", pod.getStatus().getStartTime());
          return podInfo;
        })
        .toList();
      Map<String, Object> response = new HashMap<>();
      response.put("namespace", namespace);
      response.put(COUNT, podList.size());
      response.put("pods", podList);
      return ResponseEntity.ok(response);
    } catch (ApiException e) {
      log.error("Failed to fetch pods for namespace: {}", namespace, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get cluster info
   */
  @GetMapping("/cluster-info")
  public ResponseEntity<Map<String, Object>> getClusterInfo() {
    try {
      var api = new CoreV1Api(apiClient);
      Map<String, Object> info = new HashMap<>();
      info.put("apiVersion", apiClient.getBasePath());
      var nodes = api.listNode().execute();
      info.put("nodeCount", nodes.getItems().size());
      var namespaces = api.listNamespace().execute();
      info.put("namespaceCount", namespaces.getItems().size());
      return ResponseEntity.ok(info);
    } catch (ApiException e) {
      log.error("Failed to fetch cluster info", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  private static Map<String, Object> mapService(io.kubernetes.client.openapi.models.V1Service service) {
    Map<String, Object> map = new HashMap<>();
    map.put("name", service.getMetadata().getName());
    map.put("type", service.getSpec().getType());
    map.put("clusterIP", service.getSpec().getClusterIP());
    if (service.getSpec().getPorts() != null) {
      map.put("ports", service.getSpec().getPorts().stream()
        .map((io.kubernetes.client.openapi.models.V1ServicePort port) -> {
          Map<String, Object> portMap = new HashMap<>();
          portMap.put("name", port.getName());
          portMap.put("port", port.getPort());
          portMap.put("targetPort", port.getTargetPort());
          portMap.put("protocol", port.getProtocol());
          return portMap;
        })
        .toList()
      );
    }
    return map;
  }
}
