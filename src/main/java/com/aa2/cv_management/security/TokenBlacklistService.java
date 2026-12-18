package com.aa2.cv_management.security;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revoke(String tokenId, Instant expiresAt) {
        revokedTokens.put(tokenId, expiresAt);
    }

    public boolean isRevoked(String tokenId) {
        return revokedTokens.containsKey(tokenId);
    }

    @Scheduled(fixedDelay = 10, timeUnit = TimeUnit.MINUTES)
    public void removeExpiredTokens() {
        Instant limit = Instant.now().minus(JwtService.CLOCK_SKEW);
        revokedTokens.values().removeIf(expiresAt -> expiresAt.isBefore(limit));
    }
}
