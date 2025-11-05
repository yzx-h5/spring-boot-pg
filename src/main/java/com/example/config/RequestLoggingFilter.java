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

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long start = System.currentTimeMillis();
    String method = request.getMethod();
    String uri = request.getRequestURI();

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
      log.info("[reqId={}] {} {} -> {} ({} ms)", requestId, method, uri, status, cost);
      MDC.remove("requestId");
    }
  }
}
