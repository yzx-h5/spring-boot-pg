package com.example.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestContextFilterTest {

    private final RequestContextFilter filter = new RequestContextFilter();

    @Test
    void shouldPopulateRequestIdAndExposeHeaders() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/demo");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, resp) -> {
            assertThat(req.getAttribute(RequestIdConstants.REQUEST_ID_ATTR)).isNotNull();
            assertThat(RequestIdHolder.getCurrentRequestId()).isNotBlank();
        });

        assertThat(response.getHeader(RequestIdConstants.REQUEST_ID_HEADER)).isNotBlank();
        assertThat(response.getHeader("Access-Control-Expose-Headers"))
            .contains(RequestIdConstants.REQUEST_ID_HEADER)
            .doesNotContain("x-token");
        assertThat(RequestIdHolder.getCurrentRequestId()).isNull();
    }
}
