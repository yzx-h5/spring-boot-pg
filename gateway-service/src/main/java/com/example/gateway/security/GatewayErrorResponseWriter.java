package com.example.gateway.security;

import com.example.common.api.ApiStatus;
import com.example.common.web.RequestIdConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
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

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now().toString());
        body.put("status", status.code());
        body.put("error", status.reasonPhrase());
        body.put("message", message);
        body.put("path", request.getRequestURI());
        body.put("requestId", request.getAttribute(RequestIdConstants.REQUEST_ID_ATTR));

        objectMapper.writeValue(response.getWriter(), body);
    }
}
