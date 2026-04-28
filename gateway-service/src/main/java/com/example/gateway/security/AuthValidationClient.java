package com.example.gateway.security;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthValidationClient {

    private final RestClient restClient;

    public AuthValidationClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://auth-service").build();
    }

    public AuthValidationResult validate(String authorizationHeader) {
        try {
            ValidationResponse response = restClient.post()
                .uri("/api/auth/validate")
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, resp) -> {
                    throw new InvalidTokenException();
                })
                .body(ValidationResponse.class);

            String username = response != null && response.data() != null
                ? response.data().get("username")
                : null;
            return AuthValidationResult.valid(username);
        } catch (InvalidTokenException ex) {
            return AuthValidationResult.invalid();
        } catch (RestClientException ex) {
            return AuthValidationResult.unavailable(ex.getMessage());
        }
    }

    record ValidationResponse(int statusCode, String message, Map<String, String> data) {
    }

    private static final class InvalidTokenException extends RuntimeException {
    }
}
