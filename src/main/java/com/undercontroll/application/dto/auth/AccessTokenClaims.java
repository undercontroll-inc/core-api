package com.undercontroll.application.dto.auth;

public record AccessTokenClaims(String subject, String role, boolean passwordChangeRequired) {
    public AccessTokenClaims(String subject, String role) {
        this(subject, role, false);
    }
}
