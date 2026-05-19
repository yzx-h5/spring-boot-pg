package com.example.gateway.controller;

import com.example.common.api.ApiResponse;
import com.example.common.api.ServiceInfoResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
public class GatewayInfoController {

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<ServiceInfoResponse>> info(HttpServletRequest request) {
        ServiceInfoResponse info = new ServiceInfoResponse("gateway-service", "UP");
        return ResponseEntity.ok(ApiResponse.success("查询成功", info, request.getRequestURI()));
    }
}
