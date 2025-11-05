package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.service.PdfService;

import java.io.IOException;
import java.util.Map;

@RestController
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @PostMapping(value = "/uploadPdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请上传一个 PDF 文件");
        }

        return pdfService.extractPdfContent(file.getInputStream());
    }
}
