package com.example.common.api;

import com.example.common.web.RequestIdHolder;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private int statusCode;
    private String message;
    private String path;
    private String timestamp;
    private String requestId;
    private T data;

    public ApiResponse() {
        this.timestamp = OffsetDateTime.now().toString();
        this.requestId = RequestIdHolder.getCurrentRequestId();
    }

    public ApiResponse(int statusCode, String message, String path, T data) {
        this.statusCode = statusCode;
        this.message = message;
        this.path = path;
        this.timestamp = OffsetDateTime.now().toString();
        this.requestId = RequestIdHolder.getCurrentRequestId();
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data, String path) {
        return of(ApiStatus.SUCCESS, data, path);
    }

    public static <T> ApiResponse<T> success(String path) {
        return of(ApiStatus.SUCCESS, null, path);
    }

    public static <T> ApiResponse<T> success(String message, T data, String path) {
        return of(ApiStatus.SUCCESS, message, data, path);
    }

    public static <T> ApiResponse<T> success(ApiStatus status, String message, T data, String path) {
        return of(status, message, data, path);
    }

    public static <T> ApiResponse<T> of(ApiStatus status, T data, String path) {
        return of(status, status.defaultMessage(), data, path);
    }

    public static <T> ApiResponse<T> of(ApiStatus status, String message, T data, String path) {
        return new ApiResponse<>(status.code(), message, path, data);
    }

    public static <T> ApiResponse<T> error(int statusCode, String message, String path) {
        return new ApiResponse<>(statusCode, message, path, null);
    }

    public static <T> ApiResponse<T> error(int statusCode, String message, String path, T data) {
        return new ApiResponse<>(statusCode, message, path, data);
    }

    public static <T> ApiResponse<T> error(ApiStatus status, String path) {
        return error(status, status.defaultMessage(), path);
    }

    public static <T> ApiResponse<T> error(ApiStatus status, String message, String path) {
        return of(status, message, null, path);
    }

    public static <T> ApiResponse<T> error(ApiStatus status, String message, String path, T data) {
        return of(status, message, data, path);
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

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
