package com.aa2.cv_management.security;

import com.aa2.cv_management.model.entity.Person;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public static final String ISSUER = "cv-management";
    public static final String EMAIL_CLAIM = "email";
    public static final String PASSWORD_CHANGE_CLAIM = "pwd_change_required";

    public static final Duration CLOCK_SKEW = Duration.ofSeconds(60);

    private final JwtEncoder jwtEncoder;
    private final long expirationMinutes;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${jwt.expiration-minutes}") long expirationMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.expirationMinutes = expirationMinutes;
    }

    /**
     * Génère un jeton signé (HS256) avec l'identifiant de la personne comme sujet.
     * La marque {@link #PASSWORD_CHANGE_CLAIM} n'est ajoutée que si le mot de passe provisoire
     * doit encore être remplacé.
     */
    public String generateToken(Person person) {
        Instant now = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .subject(person.getId().toString())
                .claim(EMAIL_CLAIM, person.getEmail())
                .issuedAt(now)
                .expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES));
        if (person.isMustChangePassword()) {
            claims.claim(PASSWORD_CHANGE_CLAIM, true);
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
