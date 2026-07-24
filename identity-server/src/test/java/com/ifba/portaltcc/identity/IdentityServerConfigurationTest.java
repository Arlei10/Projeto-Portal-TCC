package com.ifba.portaltcc.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifba.portaltcc.identity.config.AuthorizationServerConfig;
import com.ifba.portaltcc.identity.user.IdentityUser;
import com.ifba.portaltcc.identity.user.IdentityUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.util.UriComponentsBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestJwkConfig.class)
class IdentityServerConfigurationTest {

    private static final String SUBJECT = "99999999-9999-4999-8999-999999999999";
    private static final String EMAIL = "identity-test@example.com";
    private static final String PASSWORD = "test-only-password";
    private static final String CLIENT_ID = "portal-tcc-angular";
    private static final String REDIRECT_URI = "http://localhost:4200/auth/callback";

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IdentityUserRepository identityUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void angularClientIsPublicAndRequiresPkce() {
        RegisteredClient client = registeredClientRepository.findByClientId("portal-tcc-angular");

        assertThat(client).isNotNull();
        assertThat(client.getClientSecret()).isNull();
        assertThat(client.getClientAuthenticationMethods()).containsExactly(ClientAuthenticationMethod.NONE);
        assertThat(client.getAuthorizationGrantTypes()).containsExactly(AuthorizationGrantType.AUTHORIZATION_CODE);
        assertThat(client.getRedirectUris()).containsExactly("http://localhost:4200/auth/callback");
        assertThat(client.getPostLogoutRedirectUris()).containsExactly("http://localhost:4200/");
        assertThat(client.getScopes()).contains("openid", "profile", AuthorizationServerConfig.PROJECTS_READ_SCOPE);
        assertThat(client.getClientSettings().isRequireProofKey()).isTrue();
    }

    @Test
    void publishesOpenIdProviderMetadata() throws Exception {
        mockMvc.perform(get("/.well-known/openid-configuration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value("http://localhost:9000"))
                .andExpect(jsonPath("$.authorization_endpoint").exists())
                .andExpect(jsonPath("$.token_endpoint").exists())
                .andExpect(jsonPath("$.jwks_uri").exists());
    }

    @Test
    void publishesOnlyPublicRsaKeyThroughJwks() throws Exception {
        mockMvc.perform(get("/oauth2/jwks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kty").value("RSA"))
                .andExpect(jsonPath("$.keys[0].kid").value("test-key"))
                .andExpect(jsonPath("$.keys[0].n").exists())
                .andExpect(jsonPath("$.keys[0].e").exists())
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());
    }

    @Test
    void authenticatesUserAndIssuesTokensThroughAuthorizationCodeWithPkce() throws Exception {
        identityUserRepository.save(new IdentityUser(
                SUBJECT,
                EMAIL,
                "Identity Test User",
                passwordEncoder.encode(PASSWORD)));

        String state = "test-state";
        String codeVerifier = "0123456789012345678901234567890123456789012";
        String codeChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
                MessageDigest.getInstance("SHA-256")
                        .digest(codeVerifier.getBytes(StandardCharsets.US_ASCII)));
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/oauth2/authorize")
                        .session(session)
                        .queryParam("response_type", "code")
                        .queryParam("client_id", CLIENT_ID)
                        .queryParam("redirect_uri", REDIRECT_URI)
                        .queryParam("scope", "openid profile projects.read")
                        .queryParam("state", state)
                        .queryParam("code_challenge", codeChallenge)
                        .queryParam("code_challenge_method", "S256"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "http://localhost/login"));

        mockMvc.perform(post("/login")
                        .session(session)
                        .with(csrf())
                        .param("username", EMAIL)
                        .param("password", PASSWORD))
                .andExpect(status().isFound());

        MvcResult consentPageResult = mockMvc.perform(get("/oauth2/authorize")
                        .session(session)
                        .queryParam("response_type", "code")
                        .queryParam("client_id", CLIENT_ID)
                        .queryParam("redirect_uri", REDIRECT_URI)
                        .queryParam("scope", "openid profile projects.read")
                        .queryParam("state", state)
                        .queryParam("code_challenge", codeChallenge)
                        .queryParam("code_challenge_method", "S256"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Consent required")))
                .andReturn();

        Matcher consentStateMatcher = Pattern.compile("name=\"state\" value=\"([^\"]+)\"")
                .matcher(consentPageResult.getResponse().getContentAsString());
        assertThat(consentStateMatcher.find()).isTrue();
        String consentState = consentStateMatcher.group(1);

        MvcResult consentResult = mockMvc.perform(post("/oauth2/authorize")
                        .session(session)
                        .param("client_id", CLIENT_ID)
                        .param("state", consentState)
                        .param("scope", "profile", "projects.read"))
                .andExpect(status().isFound())
                .andReturn();

        String authorizationRedirect = consentResult.getResponse().getHeader("Location");
        assertThat(authorizationRedirect).startsWith(REDIRECT_URI);
        assertThat(UriComponentsBuilder.fromUriString(authorizationRedirect).build()
                .getQueryParams().getFirst("state")).isEqualTo(state);
        String authorizationCode = UriComponentsBuilder.fromUriString(authorizationRedirect).build()
                .getQueryParams().getFirst("code");
        assertThat(authorizationCode).isNotBlank();

        MvcResult tokenResult = mockMvc.perform(post("/oauth2/token")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "authorization_code")
                        .param("client_id", CLIENT_ID)
                        .param("redirect_uri", REDIRECT_URI)
                        .param("code", authorizationCode)
                        .param("code_verifier", codeVerifier))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.id_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").doesNotExist())
                .andReturn();

        Map<String, Object> tokenResponse = objectMapper.readValue(
                tokenResult.getResponse().getContentAsByteArray(),
                new TypeReference<>() {
                });
        Jwt accessToken = jwtDecoder.decode(tokenResponse.get("access_token").toString());
        Jwt idToken = jwtDecoder.decode(tokenResponse.get("id_token").toString());

        assertThat(accessToken.getSubject()).isEqualTo(SUBJECT);
        assertThat(accessToken.getIssuer().toString()).isEqualTo("http://localhost:9000");
        assertThat(accessToken.getAudience()).containsExactly("portal-tcc-core-api");
        assertThat(accessToken.getExpiresAt()).isAfter(accessToken.getIssuedAt());
        assertThat(accessToken.getClaimAsString("scope")).contains("projects.read");
        assertThat(idToken.getSubject()).isEqualTo(SUBJECT);
        assertThat(idToken.getClaimAsString("name")).isEqualTo("Identity Test User");
        assertThat(idToken.getClaimAsString("email")).isEqualTo(EMAIL);
    }
}
