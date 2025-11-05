package com.example.dto;

public class ApiResponse {

  private int status;
  private String message;
  private String path;
  private String timestamp;
  private Object data;

  public ApiResponse() {
  }

  public ApiResponse(int status, String message, String path, String timestamp, Object data) {
    this.status = status;
    this.message = message;
    this.path = path;
    this.timestamp = timestamp;
    this.data = data;
  }

  public int getStatus() {
    return status;
  }

  public void setStatus(int status) {
    this.status = status;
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

  public Object getData() {
    return data;
  }

  public void setData(Object data) {
    this.data = data;
  }
}
