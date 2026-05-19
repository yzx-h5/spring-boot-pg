package com.example.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/file-service")
public class FileServiceInfoController {

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
            "service", "file-service",
            "status", "UP"
        );
    }
}
