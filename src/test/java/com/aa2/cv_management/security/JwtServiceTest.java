package com.aa2.cv_management.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aa2.cv_management.config.JwtConfig;
import com.aa2.cv_management.model.entity.Person;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("test-secret-key-with-at-least-256-bits!!".getBytes());
    private static final String OTHER_SECRET =
            Base64.getEncoder().encodeToString("another-secret-key-with-256-bits-or-more".getBytes());

    private final JwtConfig jwtConfig = new JwtConfig();
    private JwtService jwtService;
    private JwtDecoder jwtDecoder;
    private TokenBlacklistService tokenBlacklistService;

    @BeforeEach
    void setUp() {
        SecretKey key = jwtConfig.jwtSecretKey(SECRET);
        jwtService = new JwtService(jwtConfig.jwtEncoder(key), 60);
        tokenBlacklistService = new TokenBlacklistService();
        jwtDecoder = jwtConfig.jwtDecoder(key, tokenBlacklistService);
    }

    @Test
    void generateToken_containsPersonIdEmailAndExpiration() {
        String token = jwtService.generateToken(createPerson(42L, "jane@example.com"));

        Jwt jwt = jwtDecoder.decode(token);

        assertEquals("42", jwt.getSubject());
        assertEquals("jane@example.com", jwt.getClaimAsString(JwtService.EMAIL_CLAIM));
        assertEquals(JwtService.ISSUER, jwt.getClaimAsString("iss"));
        assertEquals(Duration.ofMinutes(60), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
    }

    @Test
    void generateToken_isRejectedWhenSignedWithAnotherKey() {
        String token = jwtService.generateToken(createPerson(1L, "jane@example.com"));
        JwtDecoder otherDecoder =
                jwtConfig.jwtDecoder(jwtConfig.jwtSecretKey(OTHER_SECRET), new TokenBlacklistService());

        assertThrows(JwtException.class, () -> otherDecoder.decode(token));
    }

    @Test
    void generateToken_isRejectedWhenTampered() {
        String token = jwtService.generateToken(createPerson(1L, "jane@example.com"));
        String[] parts = token.split("\\.");
        String fakePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"999\",\"iss\":\"cv-management\"}".getBytes());
        String tamperedToken = parts[0] + "." + fakePayload + "." + parts[2];

        assertThrows(JwtException.class, () -> jwtDecoder.decode(tamperedToken));
    }

    @Test
    void jwtSecretKey_generatesRandom256BitKeyWhenSecretIsBlank() {
        SecretKey firstKey = jwtConfig.jwtSecretKey("");
        SecretKey secondKey = jwtConfig.jwtSecretKey("");

        assertEquals(32, firstKey.getEncoded().length);
        assertFalse(Arrays.equals(firstKey.getEncoded(), secondKey.getEncoded()));
    }

    @Test
    void tokenWithAnotherIssuer_isRejected() {
        SecretKey key = jwtConfig.jwtSecretKey(SECRET);
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("another-application")
                .subject("1")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(600))
                .build();
        String token = jwtConfig.jwtEncoder(key)
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        assertThrows(JwtException.class, () -> jwtDecoder.decode(token));
    }

    @Test
    void jwtSecretKey_rejectsSecretShorterThan32Bytes() {
        String shortSecret = Base64.getEncoder().encodeToString("too-short-secret".getBytes());

        assertThrows(IllegalStateException.class, () -> jwtConfig.jwtSecretKey(shortSecret));
    }

    @Test
    void generateToken_givesEachTokenADifferentId() {
        Person person = createPerson(1L, "jane@example.com");

        Jwt first = jwtDecoder.decode(jwtService.generateToken(person));
        Jwt second = jwtDecoder.decode(jwtService.generateToken(person));

        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void revokedToken_isRejected() {
        String token = jwtService.generateToken(createPerson(1L, "jane@example.com"));
        Jwt jwt = jwtDecoder.decode(token);

        tokenBlacklistService.revoke(jwt.getId(), jwt.getExpiresAt());

        assertThrows(JwtException.class, () -> jwtDecoder.decode(token));
    }

    @Test
    void tokenWithoutId_isRejected() {
        Instant now = Instant.now();
        String token = encode(JwtClaimsSet.builder()
                .issuer(JwtService.ISSUER)
                .subject("1")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(600))
                .build());

        assertThrows(JwtException.class, () -> jwtDecoder.decode(token));
    }

    @Test
    void revokedToken_staysRejectedDuringClockSkewAfterCleanup() {
        Instant expiresAt = Instant.now().minus(JwtService.CLOCK_SKEW).plusSeconds(30);
        String token = encode(JwtClaimsSet.builder()
                .id("recently-expired")
                .issuer(JwtService.ISSUER)
                .subject("1")
                .issuedAt(expiresAt.minusSeconds(3600))
                .expiresAt(expiresAt)
                .build());
        assertEquals("1", jwtDecoder.decode(token).getSubject());

        tokenBlacklistService.revoke("recently-expired", expiresAt);
        tokenBlacklistService.removeExpiredTokens();

        assertThrows(JwtException.class, () -> jwtDecoder.decode(token));
    }

    private String encode(JwtClaimsSet claims) {
        return jwtConfig.jwtEncoder(jwtConfig.jwtSecretKey(SECRET))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private Person createPerson(Long id, String email) {
        Person person = new Person();
        person.setId(id);
        person.setEmail(email);
        return person;
    }
}
