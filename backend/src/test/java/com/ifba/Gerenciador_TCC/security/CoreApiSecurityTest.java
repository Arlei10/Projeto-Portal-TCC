package com.ifba.Gerenciador_TCC.security;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import com.ifba.Gerenciador_TCC.projeto.interfaces.ProjetoService;
import com.ifba.Gerenciador_TCC.tipoenum.TipoUsuario;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CoreApiSecurityTest {

    private static final String PROJECTS_ENDPOINT = "/api/projetos/me";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private ProjetoService projetoService;

    @MockBean
    private AuthenticatedAcademicUser authenticatedAcademicUser;

    @Test
    void requestWithoutTokenReturnsControlled401() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Token de acesso ausente ou inválido"))
                .andExpect(jsonPath("$.path").value("/api/usuarios"));
    }

    @Test
    void invalidTokenReturnsControlled401WithoutDecoderDetails() throws Exception {
        when(jwtDecoder.decode("invalid-token"))
                .thenThrow(new BadJwtException("detalhe interno que não deve ser exposto"));

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token de acesso ausente ou inválido"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("detalhe interno"))));
    }

    @Test
    void projectRequestWithoutRequiredScopeReturnsControlled403() throws Exception {
        when(jwtDecoder.decode("token-without-scope"))
                .thenReturn(jwt("token-without-scope", null));

        mockMvc.perform(get(PROJECTS_ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-without-scope"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value(
                        "A identidade autenticada não possui permissão para este recurso"));
    }

    @Test
    void projectRequestWithRequiredScopeIsAcceptedWithoutCreatingSession() throws Exception {
        when(jwtDecoder.decode("valid-projects-token"))
                .thenReturn(jwt("valid-projects-token", "projects.read"));
        when(authenticatedAcademicUser.require(any())).thenReturn(Usuario.builder()
                .id(1L)
                .identitySubject("99999999-9999-4999-8999-999999999999")
                .nome("Usuário de teste")
                .email("security-test@example.com")
                .telefone("75000000000")
                .tipoUsuario(TipoUsuario.ORIENTANDO)
                .build());
        when(projetoService.listarProjetosVinculados(any())).thenReturn(List.of());

        mockMvc.perform(get(PROJECTS_ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-projects-token"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
    }

    @Test
    void obsoleteCoreLoginEndpointDoesNotExist() throws Exception {
        when(jwtDecoder.decode("authenticated-token"))
                .thenReturn(jwt("authenticated-token", "projects.read"));

        mockMvc.perform(post("/api/usuarios/login")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer authenticated-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW,
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("POST"))));
    }

    @Test
    void corsAllowsOnlyConfiguredAngularOrigin() throws Exception {
        mockMvc.perform(options(PROJECTS_ENDPOINT)
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));

        mockMvc.perform(options(PROJECTS_ENDPOINT)
                        .header(HttpHeaders.ORIGIN, "https://origem-nao-autorizada.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, HttpMethod.GET.name()))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private static Jwt jwt(String tokenValue, String scope) {
        Instant issuedAt = Instant.now().minusSeconds(5);
        Jwt.Builder builder = Jwt.withTokenValue(tokenValue)
                .header("alg", "RS256")
                .issuer("http://localhost:9000")
                .subject("99999999-9999-4999-8999-999999999999")
                .audience(List.of("portal-tcc-core-api"))
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(600));
        if (scope != null) {
            builder.claim("scope", scope);
        }
        return builder.build();
    }

}
