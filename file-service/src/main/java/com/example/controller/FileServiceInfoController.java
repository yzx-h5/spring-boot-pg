package com.example.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FileServiceInfoController {

    @GetMapping("/api/file-service/info")
    public Map<String, Object> info() {
        return Map.of(
            "service", "file-service",
            "status", "starter-ready",
            "message", "File service skeleton is ready. PDF endpoints remain in user-service for now."
        );
    }
}
