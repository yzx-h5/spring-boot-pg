package com.example.controller;

import com.example.exception.GlobalExceptionHandler;
import com.example.service.PdfService;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PdfControllerTest {

    private final PdfService pdfService = mock(PdfService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PdfController controller = new PdfController(pdfService);
        MethodValidationPostProcessor validationPostProcessor = new MethodValidationPostProcessor();
        validationPostProcessor.afterPropertiesSet();
        Object validatedController = validationPostProcessor.postProcessAfterInitialization(controller, "pdfController");
        mockMvc = MockMvcBuilders.standaloneSetup(validatedController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void uploadPdfReturnsUnifiedApiResponse() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "pdf-content".getBytes());
        when(pdfService.extractPdfContent(any()))
                .thenReturn(Map.of("textResults", java.util.List.of(), "debugInfo", java.util.List.of(), "colorStatistics", Map.of()));

        mockMvc.perform(multipart("/api/uploadPdf").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("PDF 内容提取成功"))
                .andExpect(jsonPath("$.data.fileName").value("report.pdf"))
                .andExpect(jsonPath("$.data.content.textResults").isArray());
    }

    @Test
    void uploadPdfRejectsNonPdfFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "text-content".getBytes());

        mockMvc.perform(multipart("/api/uploadPdf").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("仅支持上传 PDF 文件"));
    }

    @Test
    void uploadPdfRejectsEmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                new byte[0]);

        mockMvc.perform(multipart("/api/uploadPdf").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("请上传一个 PDF 文件"));
    }
}
