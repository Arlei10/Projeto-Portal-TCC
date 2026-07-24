package com.ifba.Gerenciador_TCC.usuario.domain.entity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ifba.Gerenciador_TCC.tipoenum.TipoUsuario;
import com.ifba.Gerenciador_TCC.usuario.domain.dto.UsuarioDTO;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioSerializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldNotExposeIdentitySubjectAndMustNotContainPasswordField() throws Exception {
        Usuario usuario = Usuario.builder()
                .id(1L)
                .nome("Usuário de teste")
                .email("usuario@example.com")
                .telefone("75000000000")
                .identitySubject("11111111-1111-4111-8111-111111111111")
                .tipoUsuario(TipoUsuario.ORIENTANDO)
                .build();

        String json = objectMapper.writeValueAsString(usuario);

        assertThat(json)
                .doesNotContain("senha")
                .doesNotContain("identitySubject")
                .doesNotContain("11111111-1111-4111-8111-111111111111");

        assertThat(Arrays.stream(Usuario.class.getDeclaredFields()).map(field -> field.getName()))
                .doesNotContain("senha");
        assertThat(Arrays.stream(UsuarioDTO.class.getDeclaredFields()).map(field -> field.getName()))
                .doesNotContain("senha");
    }
}
