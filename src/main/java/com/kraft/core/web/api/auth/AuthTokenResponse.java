package com.kraft.core.web.api.auth;

public record AuthTokenResponse(
        String accessToken,
        long expiresIn,
        Long memberId,
        String email,
        String role
) {
}
