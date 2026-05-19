package com.example.controller;

import com.example.common.api.ApiResponse;
import com.example.service.PdfService;
import com.example.validation.PdfFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@Tag(name = "PDF 处理", description = "PDF 文件上传和内容提取接口")
@RequestMapping("/api")
public class PdfController {

    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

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
    @SecurityRequirement(name = "")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadPdf(
            @Parameter(description = "PDF 文件", required = true)
            @PdfFile @RequestParam("file") MultipartFile file,
            HttpServletRequest request) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("content", pdfService.extractPdfContent(file.getInputStream()));
        return ResponseEntity.ok(ApiResponse.success("PDF 内容提取成功", data, request.getRequestURI()));
    }
}
