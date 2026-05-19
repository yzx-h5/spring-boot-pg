package com.example.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class ApiResponseTest {

    @Test
    void shouldIncludeRequestIdFromMdc() {
        MDC.put("requestId", "req-123");
        try {
            ApiResponse<String> response = ApiResponse.success("ok", "/demo");

            assertThat(response.getRequestId()).isEqualTo("req-123");
            assertThat(response.getStatusCode()).isEqualTo(200);
            assertThat(response.getPath()).isEqualTo("/demo");
        } finally {
            MDC.clear();
        }
    }

    @Test
    void shouldCreateResponseFromApiStatus() {
        ApiResponse<String> response = ApiResponse.error(ApiStatus.UNAUTHORIZED, "Token无效", "/auth/validate");

        assertThat(response.getStatusCode()).isEqualTo(401);
        assertThat(response.getMessage()).isEqualTo("Token无效");
        assertThat(ApiStatus.UNAUTHORIZED.httpStatus().value()).isEqualTo(401);
    }
}
