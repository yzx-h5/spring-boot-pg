package com.example.gateway.security;

import java.net.URI;
import java.util.Map;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class AuthValidationClient {

    private static final String AUTH_SERVICE_ID = "auth-service";

    private final LoadBalancerClient loadBalancerClient;
    private final RestClient restClient;

    public AuthValidationClient(LoadBalancerClient loadBalancerClient) {
        this.loadBalancerClient = loadBalancerClient;
        this.restClient = RestClient.builder().build();
    }

    public AuthValidationResult validate(String authorizationHeader) {
        ServiceInstance authService = loadBalancerClient.choose(AUTH_SERVICE_ID);
        if (authService == null) {
            return AuthValidationResult.unavailable("No available instances for " + AUTH_SERVICE_ID);
        }

        try {
            ValidationResponse response = restClient.post()
                .uri(authValidateUri(authService))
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

    private URI authValidateUri(ServiceInstance authService) {
        return UriComponentsBuilder.fromUri(authService.getUri())
            .path("/api/auth/validate")
            .build(true)
            .toUri();
    }

    record ValidationResponse(int statusCode, String message, Map<String, String> data) {
    }

    private static final class InvalidTokenException extends RuntimeException {
    }
}
