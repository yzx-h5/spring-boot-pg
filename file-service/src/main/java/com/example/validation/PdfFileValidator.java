package com.example.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

public class PdfFileValidator implements ConstraintValidator<PdfFile, MultipartFile> {

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) {
            updateMessage(context, "请上传一个 PDF 文件");
            return false;
        }

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        boolean pdfName = originalFilename != null && originalFilename.toLowerCase().endsWith(".pdf");
        boolean pdfContentType = MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType);
        return pdfName || pdfContentType;
    }

    private void updateMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}
