package com.ifba.Gerenciador_TCC.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

class AudienceValidatorTest {

    private final AudienceValidator validator = new AudienceValidator("portal-tcc-core-api");

    @Test
    void acceptsConfiguredAudience() {
        OAuth2TokenValidatorResult result = validator.validate(jwt(List.of("portal-tcc-core-api")));

        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    void rejectsDifferentAudience() {
        OAuth2TokenValidatorResult result = validator.validate(jwt(List.of("another-api")));

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors()).singleElement()
                .satisfies(error -> assertThat(error.getErrorCode()).isEqualTo("invalid_token"));
    }

    private static Jwt jwt(List<String> audience) {
        Instant issuedAt = Instant.now();
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .issuer("http://localhost:9000")
                .subject("test-subject")
                .audience(audience)
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(600))
                .build();
    }
}
