package com.aa2.cv_management.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class TokenBlacklistServiceTest {

    private final TokenBlacklistService tokenBlacklistService = new TokenBlacklistService();

    @Test
    void revokedToken_isDetected() {
        tokenBlacklistService.revoke("revoked-id", Instant.now().plusSeconds(3600));

        assertTrue(tokenBlacklistService.isRevoked("revoked-id"));
        assertFalse(tokenBlacklistService.isRevoked("other-id"));
    }

    @Test
    void removeExpiredTokens_removesOnlyTokensExpiredForLongerThanClockSkew() {
        Instant now = Instant.now();
        tokenBlacklistService.revoke("expired-long-ago", now.minus(JwtService.CLOCK_SKEW).minusSeconds(60));
        tokenBlacklistService.revoke("within-clock-skew", now.minus(JwtService.CLOCK_SKEW).plusSeconds(30));
        tokenBlacklistService.revoke("not-expired", now.plusSeconds(3600));

        tokenBlacklistService.removeExpiredTokens();

        assertFalse(tokenBlacklistService.isRevoked("expired-long-ago"));
        assertTrue(tokenBlacklistService.isRevoked("within-clock-skew"));
        assertTrue(tokenBlacklistService.isRevoked("not-expired"));
    }
}
