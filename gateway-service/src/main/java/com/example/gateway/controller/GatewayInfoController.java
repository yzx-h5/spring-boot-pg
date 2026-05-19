package com.example.gateway.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
public class GatewayInfoController {

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
            "service", "gateway-service",
            "status", "UP"
        );
    }
}
