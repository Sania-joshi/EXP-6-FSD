package com.example.jwt.security;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    private final Map<String, Long> blacklistedJtiToExpiryEpochMs = new ConcurrentHashMap<>();

    public void blacklist(String jti, Date expiresAt) {
        if (jti == null || jti.isBlank() || expiresAt == null) {
            return;
        }
        blacklistedJtiToExpiryEpochMs.put(jti, expiresAt.getTime());
    }

    public boolean isBlacklisted(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }

        Long expiry = blacklistedJtiToExpiryEpochMs.get(jti);
        if (expiry == null) {
            return false;
        }

        if (expiry <= System.currentTimeMillis()) {
            blacklistedJtiToExpiryEpochMs.remove(jti);
            return false;
        }

        return true;
    }

    // Periodic cleanup so the map doesn't grow indefinitely
    @Scheduled(fixedDelay = 60_000)
    public void cleanupExpired() {
        long now = System.currentTimeMillis();
        blacklistedJtiToExpiryEpochMs.entrySet().removeIf(entry -> entry.getValue() <= now);
    }
}
