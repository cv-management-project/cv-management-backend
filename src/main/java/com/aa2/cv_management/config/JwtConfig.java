package com.aa2.cv_management.config;

import com.aa2.cv_management.security.JwtService;
import com.aa2.cv_management.security.TokenBlacklistService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class JwtConfig {

    private static final int KEY_SIZE_BYTES = 32;

    /**
     * Clé de signature des jetons, lue depuis {@code JWT_SECRET} (Base64, au moins 256 bits).
     * Sans cette variable, une clé aléatoire est générée : les jetons ne survivent alors pas
     * à un redémarrage.
     */
    @Bean
    public SecretKey jwtSecretKey(@Value("${jwt.secret:}") String secret) {
        byte[] keyBytes;
        if (secret.isBlank()) {
            keyBytes = new byte[KEY_SIZE_BYTES];
            new SecureRandom().nextBytes(keyBytes);
        } else {
            keyBytes = Base64.getDecoder().decode(secret);
        }
        if (keyBytes.length < KEY_SIZE_BYTES) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes (256 bits) encoded in Base64.");
        }
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey, TokenBlacklistService tokenBlacklistService) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(
                new JwtTimestampValidator(JwtService.CLOCK_SKEW),
                new JwtIssuerValidator(JwtService.ISSUER),
                notRevoked(tokenBlacklistService)));
        return decoder;
    }

    private static OAuth2TokenValidator<Jwt> notRevoked(TokenBlacklistService tokenBlacklistService) {
        OAuth2Error revoked = new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "The token has been revoked.", null);
        return jwt -> jwt.getId() == null || tokenBlacklistService.isRevoked(jwt.getId())
                ? OAuth2TokenValidatorResult.failure(revoked)
                : OAuth2TokenValidatorResult.success();
    }
}
