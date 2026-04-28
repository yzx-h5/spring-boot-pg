package com.example.controller;

import com.example.common.api.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.service.PdfService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "PDF 处理", description = "PDF 文件上传和内容提取接口")
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @PostMapping(value = "/uploadPdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "上传并提取 PDF 内容", 
        description = "上传 PDF 文件，自动提取文件中的文本内容、表格数据等信息。此接口无需认证，公开访问。"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "PDF 内容提取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "文件为空或格式错误"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "PDF 解析失败")
    })
    @SecurityRequirement(name = "") // 此接口不需要认证
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadPdf(
            @Parameter(description = "PDF 文件", required = true)
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请上传一个 PDF 文件");
        }
        if (!isPdfFile(file)) {
            throw new IllegalArgumentException("仅支持上传 PDF 文件");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("content", pdfService.extractPdfContent(file.getInputStream()));
        return ResponseEntity.ok(ApiResponse.success("PDF 内容提取成功", data, request.getRequestURI()));
    }

    private boolean isPdfFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        boolean pdfName = originalFilename != null && originalFilename.toLowerCase().endsWith(".pdf");
        boolean pdfContentType = MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType);
        return pdfName || pdfContentType;
    }
}
