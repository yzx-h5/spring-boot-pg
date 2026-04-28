package com.example.gateway.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayInfoController {

    @GetMapping("/api/gateway/info")
    public Map<String, Object> info() {
        return Map.of(
            "service", "gateway-service",
            "status", "starter-ready",
            "message", "Gateway skeleton is ready. Routing has not been implemented yet."
        );
    }
}
