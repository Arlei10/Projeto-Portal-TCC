package com.ifba.portaltcc.identity.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class PersistentJwkSourceConfig {

    @Bean
    JWKSource<SecurityContext> jwkSource(
            @Value("${identity.signing.keystore-path}") String keystorePath,
            @Value("${identity.signing.keystore-password}") String keystorePassword,
            @Value("${identity.signing.key-alias}") String keyAlias) throws Exception {
        Path path = Path.of(keystorePath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Keystore de assinatura não encontrado no caminho configurado");
        }

        char[] password = keystorePassword.toCharArray();
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream input = Files.newInputStream(path)) {
            keyStore.load(input, password);
        }

        if (!(keyStore.getKey(keyAlias, password) instanceof RSAPrivateKey privateKey)) {
            throw new IllegalStateException("O alias configurado não contém uma chave privada RSA");
        }
        if (keyStore.getCertificate(keyAlias) == null
                || !(keyStore.getCertificate(keyAlias).getPublicKey() instanceof RSAPublicKey publicKey)) {
            throw new IllegalStateException("O alias configurado não contém um certificado com chave pública RSA");
        }

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(keyAlias)
                .build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }
}
