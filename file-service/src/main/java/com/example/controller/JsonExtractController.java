package com.example.controller;

import com.example.common.api.ApiResponse;
import com.example.service.JsonExtractService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class JsonExtractController {

    private final JsonExtractService jsonExtractService;

    public JsonExtractController(JsonExtractService jsonExtractService) {
        this.jsonExtractService = jsonExtractService;
    }

    @GetMapping("/extractToExcel")
    public void extractToExcel(HttpServletResponse response) throws Exception {
        Map<String, Object> result = jsonExtractService.extractFromResources();

        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"extraction.xlsx\"");

        jsonExtractService.writeToExcel(result, response.getOutputStream());
    }

    @PostMapping("/extractToJson")
    public ResponseEntity<ApiResponse<Map<String, Object>>> extractToJson(
            @RequestParam("jsonFile") MultipartFile jsonFile,
            @RequestParam("configFile") MultipartFile configFile,
            HttpServletRequest request
    ) throws Exception {
        Map<String, Object> data = jsonExtractService.extractData(
                jsonFile.getInputStream(),
                configFile.getInputStream());
        return ResponseEntity.ok(ApiResponse.success("JSON 提取成功", data, request.getRequestURI()));
    }
}
