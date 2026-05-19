package com.example.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.example.service.JsonService;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class JsonController {

    @Autowired
    private JsonService jsonService;

    @GetMapping("/extractToExcel")
    public void extractToExcel(HttpServletResponse response) throws Exception {
        Map<String, Object> result = jsonService.extractFromResources();

        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"extraction.xlsx\"");

        jsonService.writeToExcel(result, response.getOutputStream());
    }

    @PostMapping("/extractToJson")
    public Map<String, Object> extractToJson(
            @RequestParam("jsonFile") MultipartFile jsonFile,
            @RequestParam("configFile") MultipartFile configFile
    ) throws Exception {
        return jsonService.extractData(jsonFile.getInputStream(), configFile.getInputStream());
    }

}
