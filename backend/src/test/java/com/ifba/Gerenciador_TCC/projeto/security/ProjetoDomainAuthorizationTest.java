package com.ifba.Gerenciador_TCC.projeto.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.ifba.Gerenciador_TCC.projeto.domain.entity.Projeto;
import com.ifba.Gerenciador_TCC.projeto.repository.ProjetoRepository;
import com.ifba.Gerenciador_TCC.tipoenum.TipoCurso;
import com.ifba.Gerenciador_TCC.tipoenum.TipoProjeto;
import com.ifba.Gerenciador_TCC.tipoenum.TipoUsuario;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import com.ifba.Gerenciador_TCC.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjetoDomainAuthorizationTest {

    private static final String COORDINATOR_SUB = "11111111-1111-4111-8111-111111111111";
    private static final String ADVISOR_SUB = "22222222-2222-4222-8222-222222222222";
    private static final String STUDENT_ONE_SUB = "33333333-3333-4333-8333-333333333333";
    private static final String STUDENT_TWO_SUB = "44444444-4444-4444-8444-444444444444";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @MockBean
    private JwtDecoder jwtDecoder;

    private Usuario coordinator;
    private Usuario advisor;
    private Usuario studentOne;
    private Usuario studentTwo;
    private Projeto projectOne;
    private Projeto projectTwo;

    @BeforeEach
    void setUp() {
        projetoRepository.deleteAll();
        usuarioRepository.deleteAll();

        coordinator = usuarioRepository.save(user(
                COORDINATOR_SUB, "Coordenador", "coordenador-domain@example.com", TipoUsuario.COORDENADOR));
        advisor = usuarioRepository.save(user(
                ADVISOR_SUB, "Orientador", "orientador-domain@example.com", TipoUsuario.ORIENTADOR));
        studentOne = usuarioRepository.save(user(
                STUDENT_ONE_SUB, "Orientando 1", "orientando1-domain@example.com", TipoUsuario.ORIENTANDO));
        studentTwo = usuarioRepository.save(user(
                STUDENT_TWO_SUB, "Orientando 2", "orientando2-domain@example.com", TipoUsuario.ORIENTANDO));

        projectOne = projetoRepository.save(project("Projeto do orientando 1", advisor, studentOne));
        projectTwo = projetoRepository.save(project("Projeto do orientando 2", advisor, studentTwo));

        when(jwtDecoder.decode("coordinator-token")).thenReturn(jwt("coordinator-token", COORDINATOR_SUB));
        when(jwtDecoder.decode("advisor-token")).thenReturn(jwt("advisor-token", ADVISOR_SUB));
        when(jwtDecoder.decode("student-one-token")).thenReturn(jwt("student-one-token", STUDENT_ONE_SUB));
        when(jwtDecoder.decode("student-two-token")).thenReturn(jwt("student-two-token", STUDENT_TWO_SUB));
        when(jwtDecoder.decode("orphan-identity-token")).thenReturn(jwt(
                "orphan-identity-token", "99999999-9999-4999-8999-999999999999"));
    }

    @Test
    void linkedStudentCanAccessOwnProject() throws Exception {
        mockMvc.perform(get("/api/projetos/{id}", projectOne.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-one-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectOne.getId()));
    }

    @Test
    void changingProjectIdDoesNotGrantAccessToAnotherStudentProject() throws Exception {
        mockMvc.perform(get("/api/projetos/{id}", projectOne.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-two-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void linkedAdvisorAndCoordinatorCanAccessProject() throws Exception {
        mockMvc.perform(get("/api/projetos/{id}", projectOne.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer advisor-token"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/projetos/{id}", projectOne.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer coordinator-token"))
                .andExpect(status().isOk());
    }

    @Test
    void meEndpointDerivesStudentProjectsFromTokenSubject() throws Exception {
        mockMvc.perform(get("/api/projetos/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-one-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(projectOne.getId()));
    }

    @Test
    void academicUserMeEndpointAlsoDerivesUserFromTokenSubject() throws Exception {
        mockMvc.perform(get("/api/usuarios/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-one-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studentOne.getId()))
                .andExpect(jsonPath("$.email").value("orientando1-domain@example.com"))
                .andExpect(jsonPath("$.identitySubject").doesNotExist());
    }

    @Test
    void projectSummaryEndpointAlsoUsesTokenSubject() throws Exception {
        mockMvc.perform(get("/api/projetos/me/info")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-one-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(projectOne.getId()))
                .andExpect(jsonPath("$[0].titulo").value("Projeto do orientando 1"));
    }

    @Test
    void coordinatorMeEndpointProvidesAdministrativeView() throws Exception {
        mockMvc.perform(get("/api/projetos/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer coordinator-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void changingAcademicUserIdInUrlIsRejected() throws Exception {
        mockMvc.perform(get("/api/projetos/info-projeto-orientando/{id}", studentOne.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer student-two-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void identityWithoutAcademicUserIsRejected() throws Exception {
        mockMvc.perform(get("/api/projetos/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer orphan-identity-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void coordinatorReceivesControlled404ForUnknownProject() throws Exception {
        mockMvc.perform(get("/api/projetos/{id}", 999999L)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer coordinator-token"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/projetos/999999"));
    }

    private static Usuario user(String subject, String name, String email, TipoUsuario type) {
        return Usuario.builder()
                .identitySubject(subject)
                .nome(name)
                .email(email)
                .telefone("75000000000")
                .tipoUsuario(type)
                .build();
    }

    private static Projeto project(String title, Usuario advisor, Usuario student) {
        return Projeto.builder()
                .orientadorId(advisor)
                .orientandoId(student)
                .tituloProjeto(title)
                .descricaoProjeto("Projeto para teste de autorização de domínio")
                .dataCadastro(LocalDate.now())
                .dataUltimaAtualizacao(LocalDate.now())
                .horasOrientacao(1)
                .progresso(10)
                .urlImagemCard("assets/test.jpg")
                .tipoCurso(TipoCurso.ADS)
                .tipoProjeto(TipoProjeto.TCC)
                .build();
    }

    private static Jwt jwt(String tokenValue, String subject) {
        Instant issuedAt = Instant.now().minusSeconds(5);
        return Jwt.withTokenValue(tokenValue)
                .header("alg", "RS256")
                .issuer("http://localhost:9000")
                .subject(subject)
                .audience(List.of("portal-tcc-core-api"))
                .claim("scope", "projects.read")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(600))
                .build();
    }
}
