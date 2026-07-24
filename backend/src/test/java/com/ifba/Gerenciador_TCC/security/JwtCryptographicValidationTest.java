package com.ifba.Gerenciador_TCC.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtCryptographicValidationTest {

    private static final String ISSUER = "http://localhost:9000";
    private static final String AUDIENCE = "portal-tcc-core-api";

    private static RSAPublicKey publicKey;
    private static JwtEncoder trustedEncoder;
    private static JwtDecoder decoder;

    @BeforeAll
    static void createCryptographicMaterial() throws Exception {
        KeyPair trustedKeyPair = generateKeyPair();
        publicKey = (RSAPublicKey) trustedKeyPair.getPublic();
        trustedEncoder = encoder(trustedKeyPair, "trusted-test-key");

        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
        jwtDecoder.setJwtValidator(ApiSecurityConfig.jwtValidator(ISSUER, AUDIENCE));
        decoder = jwtDecoder;
    }

    @Test
    void acceptsValidSignedTokenWithExpectedIssuerAndAudience() {
        Jwt jwt = decoder.decode(token(trustedEncoder, ISSUER, AUDIENCE, validIssuedAt(), validExpiresAt()));

        assertThat(jwt.getSubject()).isEqualTo("test-subject");
        assertThat(jwt.getAudience()).contains(AUDIENCE);
    }

    @Test
    void rejectsExpiredToken() {
        Instant issuedAt = Instant.now().minusSeconds(1200);
        String token = token(trustedEncoder, ISSUER, AUDIENCE, issuedAt, issuedAt.plusSeconds(300));

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTokenWithWrongIssuer() {
        String token = token(
                trustedEncoder,
                "https://issuer-incorreto.example",
                AUDIENCE,
                validIssuedAt(),
                validExpiresAt());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTokenWithWrongAudience() {
        String token = token(
                trustedEncoder,
                ISSUER,
                "another-api",
                validIssuedAt(),
                validExpiresAt());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTokenSignedByUntrustedKey() throws Exception {
        JwtEncoder untrustedEncoder = encoder(generateKeyPair(), "untrusted-test-key");
        String token = token(untrustedEncoder, ISSUER, AUDIENCE, validIssuedAt(), validExpiresAt());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTokenWhoseCompactContentWasTampered() {
        String token = token(trustedEncoder, ISSUER, AUDIENCE, validIssuedAt(), validExpiresAt());
        String[] segments = token.split("\\.");
        int position = segments[1].length() / 2;
        char replacement = segments[1].charAt(position) == 'A' ? 'B' : 'A';
        segments[1] = segments[1].substring(0, position)
                + replacement
                + segments[1].substring(position + 1);
        String tamperedToken = String.join(".", segments);

        assertThatThrownBy(() -> decoder.decode(tamperedToken)).isInstanceOf(JwtException.class);
    }

    private static JwtEncoder encoder(KeyPair keyPair, String keyId) {
        RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID(keyId)
                .build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    private static KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static String token(
            JwtEncoder encoder,
            String issuer,
            String audience,
            Instant issuedAt,
            Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("test-subject")
                .audience(List.of(audience))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("scope", "projects.read")
                .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private static Instant validIssuedAt() {
        return Instant.now().minusSeconds(5);
    }

    private static Instant validExpiresAt() {
        return Instant.now().plusSeconds(600);
    }
}
