package com.example.exception;

import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Object>> handleDuplicateResource(DuplicateResourceException ex,
                                                                       HttpServletRequest request) {
        return new ResponseEntity<>(
            ApiResponse.error(ApiStatus.CONFLICT, ex.getMessage(), request.getRequestURI()),
            ApiStatus.CONFLICT.httpStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
        MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            errors.put(fieldName, error.getDefaultMessage());
        });
        return new ResponseEntity<>(
            ApiResponse.error(ApiStatus.BAD_REQUEST, "参数校验失败", request.getRequestURI(), errors),
            ApiStatus.BAD_REQUEST.httpStatus());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException ex,
                                                                     HttpServletRequest request) {
        return new ResponseEntity<>(
            ApiResponse.error(ApiStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI()),
            ApiStatus.BAD_REQUEST.httpStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        return new ResponseEntity<>(
            ApiResponse.error(ApiStatus.INTERNAL_SERVER_ERROR, request.getRequestURI()),
            ApiStatus.INTERNAL_SERVER_ERROR.httpStatus());
    }
}
