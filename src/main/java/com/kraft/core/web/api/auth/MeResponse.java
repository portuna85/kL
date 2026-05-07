package com.kraft.core.web.api.auth;

import java.time.Instant;

public record MeResponse(
        Long id,
        String email,
        String role,
        Instant createdAt
) {
}
