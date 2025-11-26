package com.example.authdemo.security;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class JwtUtil {

    private final String SECRET_KEY = "myverylongsecuresecretkeythatisatleast32bytes!";
    private final long EXPIRATION = 1000 * 60 * 3; // 3 minutes
    private final long REMEMBER_ME_EXPIRATION = 1000L * 60 * 60 * 24 * 7; // 7 days

    private Set<String> blacklistedTokens = new HashSet<>();

    public void invalidateToken(String token) {
        if (token != null) blacklistedTokens.add(token);
    }

    public boolean isTokenInvalid(String token) {
        return blacklistedTokens.contains(token);
    }

    public String generateToken(String email, boolean rememberMe) {
        long expirationTime = rememberMe ? REMEMBER_ME_EXPIRATION : EXPIRATION;

        return Jwts.builder()
                .setId(UUID.randomUUID().toString())         // jti
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public String getJti(String token) {
        return parseClaims(token).getId();
    }

    public Date getExpiration(String token) {
        return parseClaims(token).getExpiration();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}