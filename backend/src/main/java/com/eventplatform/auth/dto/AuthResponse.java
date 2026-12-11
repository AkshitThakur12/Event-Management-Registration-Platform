package com.eventplatform.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        OrganizationResponse organization
) {
}
