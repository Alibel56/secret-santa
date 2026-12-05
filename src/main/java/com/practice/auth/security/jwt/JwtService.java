package com.practice.auth.security.jwt;

import com.practice.auth.dto.response.JwtAuthenticationResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtService {
    private static final String TOKEN_TYPE = "token_type";
    private final SecretKey signingKey;
    private final long accessTokenMinutes;
    private final long refreshTokenDays;

    public JwtService(
            @Value("${app.security.jwt.secret}") String jwtSecret,
            @Value("${app.security.jwt.access-token-minutes:15}") long accessTokenMinutes,
            @Value("${app.security.jwt.refresh-token-days:7}") long refreshTokenDays
    ) {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("APP_JWT_SECRET must be configured");
        }
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenMinutes = accessTokenMinutes;
        this.refreshTokenDays = refreshTokenDays;
    }

    public JwtAuthenticationResponse generateAuthToken(String email) {
        return JwtAuthenticationResponse.builder()
                .token(generateToken(email, "access", Instant.now().plusSeconds(accessTokenMinutes * 60)))
                .refreshToken(generateToken(email, "refresh", Instant.now().plusSeconds(refreshTokenDays * 86400)))
                .build();
    }

    public JwtAuthenticationResponse refreshBaseToken(String email, String refreshToken) {
        return JwtAuthenticationResponse.builder()
                .token(generateToken(email, "access", Instant.now().plusSeconds(accessTokenMinutes * 60)))
                .refreshToken(refreshToken)
                .build();
    }

    public String getEmailFromToken(String token) {
        return parse(token).getSubject();
    }

    public boolean validateJwtToken(String token) {
        try { parse(token); return true; }
        catch (Exception exception) { return false; }
    }

    public boolean validateAccessToken(String token) {
        try { return "access".equals(parse(token).get(TOKEN_TYPE, String.class)); }
        catch (Exception exception) { return false; }
    }

    public boolean validateRefreshToken(String token) {
        try { return "refresh".equals(parse(token).get(TOKEN_TYPE, String.class)); }
        catch (Exception exception) { return false; }
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }

    private String generateToken(String email, String type, Instant expiresAt) {
        return Jwts.builder()
                .subject(email)
                .claim(TOKEN_TYPE, type)
                .issuedAt(new Date())
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }
}
