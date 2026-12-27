package io.github.pulinmori.campussphere.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import java.time.Instant;
import java.util.Base64;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JwtService {

    static final int TTL = 900;

    private static final String ISSUER = "campussphere";

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    private final AccountRepository accounts;

    public JwtService(
            @Value("${CAMPUS_JWT_KEY}") String secret,
            AccountRepository accounts
    ) {

        this.accounts = accounts;

        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length != 32) {
            throw new IllegalArgumentException(
                    "Expected 32 key bytes"
            );
        }

        var hmac = new SecretKeySpec(key, "HmacSHA256");

        encoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(hmac)
        );

        var verifier = NimbusJwtDecoder
                .withSecretKey(hmac)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        verifier.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(ISSUER)
        );

        decoder = verifier;
    }

    public JwtDecoder decoder() {
        return decoder;
    }

    String issue(Account account) {

        Instant now = Instant.now();

        var claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(account.id.toString())
                .audience(List.of("campus-api"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(TTL))
                .claim("session", account.sessionNo)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims
                )
        ).getTokenValue();
    }

    @Transactional(readOnly = true)
    public JwtAuthenticationToken authenticate(Jwt jwt) {

        if (jwt.getExpiresAt() == null
                || !jwt.getExpiresAt().isAfter(Instant.now())
                || jwt.getAudience() == null
                || !jwt.getAudience().contains("campus-api")
                || !(jwt.getClaim("session") instanceof Number session)) {

            throw new InvalidBearerTokenException(
                    "Invalid token"
            );
        }

        Account account = accounts.findById(
                Long.valueOf(jwt.getSubject())
        ).orElseThrow(() ->
                new InvalidBearerTokenException(
                        "Invalid account"
                )
        );

        if (!account.enabled
                || account.sessionNo != session.longValue()) {

            throw new InvalidBearerTokenException(
                    "Session ended"
            );
        }

        return new JwtAuthenticationToken(
                jwt,
                account.roles.stream()
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.name()
                        ))
                        .toList()
        );
    }
}