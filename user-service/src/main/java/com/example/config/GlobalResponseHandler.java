package com.example.config;

import com.example.common.api.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 全局响应处理器 - 统一包装所有响应
 */
@RestControllerAdvice
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

  private final ObjectMapper objectMapper;

  public GlobalResponseHandler(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
    // 如果已经是 ApiResponse 类型,不需要再包装
    return !returnType.getParameterType().equals(ApiResponse.class);
  }

  @Override
  public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
      Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
      ServerHttpResponse response) {

    String path = request.getURI().getPath();

    // 跳过 Swagger 和 Actuator 端点
    if (path.startsWith("/swagger") || path.startsWith("/v3/api-docs") || path.startsWith("/actuator")) {
      return body;
    }

    // 如果已经是 ApiResponse,直接返回
    if (body instanceof ApiResponse) {
      return body;
    }

    // 包装成统一响应格式
    ApiResponse<Object> apiResponse = ApiResponse.success(body, path);

    // 处理 String 类型的返回值(需要特殊处理,否则会报错)
    if (returnType.getParameterType().equals(String.class)) {
      try {
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return objectMapper.writeValueAsString(apiResponse);
      } catch (JsonProcessingException e) {
        throw new RuntimeException("JSON 序列化失败", e);
      }
    }

    return apiResponse;
  }
}
