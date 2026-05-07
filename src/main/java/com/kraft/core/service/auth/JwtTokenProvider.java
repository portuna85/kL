package com.kraft.core.service.auth;

import com.kraft.core.config.JwtProperties;
import com.kraft.core.domain.member.MemberRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long ttl;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        byte[] keyBytes = jwtProperties.secret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "KRAFT_JWT_SECRET 길이가 부족합니다. 최소 32바이트 필요, 현재 " + keyBytes.length + "바이트.");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.ttl = jwtProperties.ttl();
    }

    public String createToken(Long memberId, String email, MemberRole role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(ttl);
        return Jwts.builder()
                .subject(String.valueOf(memberId))
                .claim("email", email)
                .claim("role", role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getTtlSeconds() {
        return ttl;
    }
}
