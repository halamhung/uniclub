package com.example.jwt.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.key}")
    private String jwtKey;

    public String decodeJwtKey(String token) {
        return parseToken(token).getSubject();
    }

    // Kiểm tra chữ ký HMAC và hạn sử dụng trước khi đọc dữ liệu JWT.
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateToken(String email) {
        return generateToken(email, null);
    }

    public String generateToken(String email, String role) {
        Instant expiresAt = Instant.now().plusSeconds(8 * 60 * 60);

        return Jwts.builder()
                .expiration(Date.from(expiresAt))
                .subject(email)
                .claim("role", role)
                .signWith(signingKey())
                .compact();
    }

    public String extractSubject(String token) {
        return decodeJwtKey(token);
    }
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtKey));
    }
}
