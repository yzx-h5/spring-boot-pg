package com.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
  
  // 慢请求阈值 (毫秒)
  private static final long SLOW_REQUEST_THRESHOLD = 1000;
  // 非常慢的请求阈值 (毫秒)
  private static final long VERY_SLOW_REQUEST_THRESHOLD = 3000;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long start = System.currentTimeMillis();
    String method = request.getMethod();
    String uri = request.getRequestURI();
    
    // 跳过对健康检查端点的日志记录
    if (shouldNotLog(uri)) {
      filterChain.doFilter(request, response);
      return;
    }

    String requestId = request.getHeader("X-Request-Id");
    if (requestId == null || requestId.isEmpty()) {
      requestId = UUID.randomUUID().toString();
    }
    MDC.put("requestId", requestId);
    response.setHeader("X-Request-Id", requestId);

    String expose = response.getHeader("Access-Control-Expose-Headers");
    String exposeVals = "X-Request-Id,x-token";
    if (expose == null || expose.isEmpty()) {
      response.setHeader("Access-Control-Expose-Headers", exposeVals);
    } else if (!expose.toLowerCase().contains("x-request-id") || !expose.toLowerCase().contains("x-token")) {
      response.setHeader("Access-Control-Expose-Headers", expose + ", " + exposeVals);
    }

    try {
      filterChain.doFilter(request, response);
    } finally {
      long cost = System.currentTimeMillis() - start;
      int status = response.getStatus();
      logRequest(requestId, method, uri, status, cost);
      MDC.remove("requestId");
    }
  }
  
  /**
   * 判断是否应该跳过日志记录
   */
  private boolean shouldNotLog(String uri) {
    return uri.startsWith("/actuator/health") || 
           uri.startsWith("/actuator/metrics") ||
           uri.equals("/favicon.ico");
  }
  
  /**
   * 根据响应状态和耗时智能记录日志
   */
  private void logRequest(String requestId, String method, String uri, int status, long cost) {
    String logMessage = String.format("%s %s -> %d (%d ms)", method, uri, status, cost);
    
    // 5xx 服务器错误 - ERROR 级别
    if (status >= 500) {
      log.error("[reqId={}] [SERVER_ERROR] {}", requestId, logMessage);
    }
    // 4xx 客户端错误 - WARN 级别
    else if (status >= 400) {
      log.warn("[reqId={}] [CLIENT_ERROR] {}", requestId, logMessage);
    }
    // 非常慢的请求 - WARN 级别
    else if (cost >= VERY_SLOW_REQUEST_THRESHOLD) {
      log.warn("[reqId={}] [VERY_SLOW] {}", requestId, logMessage);
    }
    // 慢请求 - WARN 级别
    else if (cost >= SLOW_REQUEST_THRESHOLD) {
      log.warn("[reqId={}] [SLOW] {}", requestId, logMessage);
    }
    // 正常请求 - DEBUG 级别
    else {
      log.debug("[reqId={}] {}", requestId, logMessage);
    }
  }
}
