package com.example.gateway.security;

public record AuthValidationResult(boolean valid, String username, boolean serviceUnavailable, String cause) {

    public static AuthValidationResult valid(String username) {
        return new AuthValidationResult(true, username, false, null);
    }

    public static AuthValidationResult invalid() {
        return new AuthValidationResult(false, null, false, null);
    }

    public static AuthValidationResult unavailable(String cause) {
        return new AuthValidationResult(false, null, true, cause);
    }
}
