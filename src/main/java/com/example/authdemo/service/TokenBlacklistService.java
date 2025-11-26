package com.example.authdemo.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    // jti -> expirationMillis (epoch)
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    public void blacklist(String jti, long expirationEpochMillis) {
        // Store until token would naturally expire
        blacklist.put(jti, expirationEpochMillis);
    }

    public boolean isBlacklisted(String jti) {
        Long exp = blacklist.get(jti);
        if (exp == null) return false;
        // Auto-clean expired entries
        if (exp < System.currentTimeMillis()) {
            blacklist.remove(jti);
            return false;
        }
        return true;
    }
}