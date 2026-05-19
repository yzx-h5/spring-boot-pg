package com.example.exception;

import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理器 - 统一异常响应格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 资源未找到异常
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(
            ResourceNotFoundException ex, 
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.NOT_FOUND.httpStatus());
    }

    /**
     * 资源重复异常
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Object>> handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.CONFLICT,
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.CONFLICT.httpStatus());
    }

    /**
     * 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.error(
                ApiStatus.BAD_REQUEST,
                "参数校验失败",
                request.getRequestURI(),
                errors
        );
        return new ResponseEntity<>(response, ApiStatus.BAD_REQUEST.httpStatus());
    }

    /**
     * 请求参数缺失异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.BAD_REQUEST,
                "缺少必填参数: " + ex.getParameterName(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.BAD_REQUEST.httpStatus());
    }

    /**
     * 参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.BAD_REQUEST,
                "参数类型错误: " + ex.getName(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.BAD_REQUEST.httpStatus());
    }

    /**
     * 请求体格式错误
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleUnreadableMessage(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.BAD_REQUEST,
                "请求体格式错误",
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.BAD_REQUEST.httpStatus());
    }

    /**
     * 认证失败异常
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.UNAUTHORIZED,
                "用户名或密码错误",
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.UNAUTHORIZED.httpStatus());
    }

    /**
     * 访问拒绝异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.FORBIDDEN,
                "没有访问权限",
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.FORBIDDEN.httpStatus());
    }

    /**
     * 非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.BAD_REQUEST.httpStatus());
    }

    /**
     * 上传文件过大异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Object>> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.PAYLOAD_TOO_LARGE,
                "上传文件过大，单个文件不能超过 20MB",
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.PAYLOAD_TOO_LARGE.httpStatus());
    }

    /**
     * 通用异常处理
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex,
            HttpServletRequest request) {
        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        
        ApiResponse<Object> response = ApiResponse.error(
                ApiStatus.INTERNAL_SERVER_ERROR,
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, ApiStatus.INTERNAL_SERVER_ERROR.httpStatus());
    }
}
