package com.ifba.Gerenciador_TCC.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(JwtResourceServerHttpTest.TestJwtConfiguration.class)
class JwtResourceServerHttpTest {

    private static final String ISSUER = "http://localhost:9000";
    private static final String AUDIENCE = "portal-tcc-core-api";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder trustedTestEncoder;

    @Test
    void validTokenReachesProtectedCoreEndpoint() throws Exception {
        performWith(token(trustedTestEncoder, ISSUER, AUDIENCE, validIssuedAt(), validExpiresAt()))
                .andExpect(status().isOk());
    }

    @Test
    void expiredTokenReturns401() throws Exception {
        Instant issuedAt = Instant.now().minusSeconds(1200);
        String token = token(trustedTestEncoder, ISSUER, AUDIENCE, issuedAt, issuedAt.plusSeconds(300));

        expectControlled401(token);
    }

    @Test
    void wrongIssuerReturns401() throws Exception {
        expectControlled401(token(
                trustedTestEncoder,
                "https://issuer-incorreto.example",
                AUDIENCE,
                validIssuedAt(),
                validExpiresAt()));
    }

    @Test
    void wrongAudienceReturns401() throws Exception {
        expectControlled401(token(
                trustedTestEncoder,
                ISSUER,
                "another-api",
                validIssuedAt(),
                validExpiresAt()));
    }

    @Test
    void invalidSignatureReturns401() throws Exception {
        JwtEncoder untrustedEncoder = encoder(generateKeyPair(), "untrusted-http-test-key");
        expectControlled401(token(
                untrustedEncoder,
                ISSUER,
                AUDIENCE,
                validIssuedAt(),
                validExpiresAt()));
    }

    @Test
    void tamperedTokenReturns401() throws Exception {
        String token = token(trustedTestEncoder, ISSUER, AUDIENCE, validIssuedAt(), validExpiresAt());
        String[] segments = token.split("\\.");
        int position = segments[1].length() / 2;
        char replacement = segments[1].charAt(position) == 'A' ? 'B' : 'A';
        segments[1] = segments[1].substring(0, position)
                + replacement
                + segments[1].substring(position + 1);

        expectControlled401(String.join(".", segments));
    }

    private org.springframework.test.web.servlet.ResultActions performWith(String token) throws Exception {
        return mockMvc.perform(get("/api/usuarios")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private void expectControlled401(String token) throws Exception {
        performWith(token)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Token de acesso ausente ou inválido"));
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

    @TestConfiguration(proxyBeanMethods = false)
    static class TestJwtConfiguration {

        private static final KeyPair TRUSTED_KEY_PAIR = createKeyPair();

        @Bean
        @Primary
        JwtDecoder testJwtDecoder() {
            NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(
                    (RSAPublicKey) TRUSTED_KEY_PAIR.getPublic()).build();
            decoder.setJwtValidator(ApiSecurityConfig.jwtValidator(ISSUER, AUDIENCE));
            return decoder;
        }

        @Bean
        JwtEncoder trustedTestEncoder() {
            return encoder(TRUSTED_KEY_PAIR, "trusted-http-test-key");
        }

        private static KeyPair createKeyPair() {
            try {
                return generateKeyPair();
            } catch (Exception exception) {
                throw new IllegalStateException("Não foi possível gerar a chave RSA de teste", exception);
            }
        }
    }
}
