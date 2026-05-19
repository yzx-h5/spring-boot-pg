package com.example.gateway.security;

import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import com.example.common.web.RequestIdConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class GatewayErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public GatewayErrorResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(HttpServletRequest request,
                      HttpServletResponse response,
                      ApiStatus status,
                      String message) throws IOException {
        response.setStatus(status.code());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ApiResponse<Object> body = ApiResponse.error(status, message, request.getRequestURI());
        Object requestId = request.getAttribute(RequestIdConstants.REQUEST_ID_ATTR);
        if (requestId instanceof String requestIdValue) {
            body.setRequestId(requestIdValue);
        }

        objectMapper.writeValue(response.getWriter(), body);
    }
}
