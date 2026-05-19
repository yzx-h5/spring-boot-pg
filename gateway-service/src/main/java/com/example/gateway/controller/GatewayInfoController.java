package com.example.gateway.controller;

import java.util.List;
import java.util.Map;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.server.mvc.config.GatewayMvcProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayInfoController {

    private final GatewayMvcProperties gatewayMvcProperties;
    private final DiscoveryClient discoveryClient;

    public GatewayInfoController(GatewayMvcProperties gatewayMvcProperties, DiscoveryClient discoveryClient) {
        this.gatewayMvcProperties = gatewayMvcProperties;
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/api/gateway/info")
    public Map<String, Object> info() {
        return Map.of(
            "service", "gateway-service",
            "status", "starter-ready",
            "message", "Gateway skeleton is ready. Routing has not been implemented yet."
        );
    }

    @GetMapping("/api/gateway/routes")
    public List<Map<String, String>> routes() {
        return gatewayMvcProperties.getRoutes().stream()
            .map(route -> Map.of(
                "id", route.getId(),
                "uri", route.getUri().toString()
            ))
            .toList();
    }

    @GetMapping("/api/gateway/discovery")
    public Map<String, Object> discovery() {
        return Map.of(
            "services", discoveryClient.getServices(),
            "authServiceInstances", instances("auth-service"),
            "userServiceInstances", instances("user-service"),
            "fileServiceInstances", instances("file-service")
        );
    }

    private List<Map<String, Object>> instances(String serviceId) {
        return discoveryClient.getInstances(serviceId).stream()
            .map(this::instance)
            .toList();
    }

    private Map<String, Object> instance(ServiceInstance instance) {
        return Map.of(
            "serviceId", instance.getServiceId(),
            "host", instance.getHost(),
            "port", instance.getPort(),
            "uri", instance.getUri().toString(),
            "secure", instance.isSecure()
        );
    }
}
