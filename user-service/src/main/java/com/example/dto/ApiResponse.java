package com.example.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一 API 响应格式
 * @param <T> 数据类型
 */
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

  // 成功响应 - 带数据
  public static <T> ApiResponse<T> success(T data, String path) {
    return new ApiResponse<>(200, "Success", path, data);
  }

  // 成功响应 - 无数据
  public static <T> ApiResponse<T> success(String path) {
    return new ApiResponse<>(200, "Success", path, null);
  }

  // 成功响应 - 自定义消息
  public static <T> ApiResponse<T> success(String message, T data, String path) {
    return new ApiResponse<>(200, message, path, data);
  }

  // 错误响应
  public static <T> ApiResponse<T> error(int statusCode, String message, String path) {
    return new ApiResponse<>(statusCode, message, path, null);
  }

  // 错误响应 - 带数据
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

  public T getData() {
    return data;
  }

  public void setData(T data) {
    this.data = data;
  }
}
