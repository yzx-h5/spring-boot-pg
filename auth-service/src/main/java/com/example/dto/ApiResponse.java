package com.example.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private int statusCode;
    private String message;
    private String path;
    private String timestamp;
    private T data;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public ApiResponse(int statusCode, String message, String path, T data) {
        this.statusCode = statusCode;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.data = data;
    }

    public static <T> ApiResponse<T> success(String message, T data, String path) {
        return new ApiResponse<>(200, message, path, data);
    }

    public static <T> ApiResponse<T> error(int statusCode, String message, String path) {
        return new ApiResponse<>(statusCode, message, path, null);
    }

    public static <T> ApiResponse<T> error(int statusCode, String message, String path, T data) {
        return new ApiResponse<>(statusCode, message, path, data);
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public T getData() {
        return data;
    }
}
