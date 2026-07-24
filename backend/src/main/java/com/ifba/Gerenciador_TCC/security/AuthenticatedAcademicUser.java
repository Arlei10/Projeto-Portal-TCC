package com.ifba.Gerenciador_TCC.security;

import com.ifba.Gerenciador_TCC.exceptions.NotFoundException;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import com.ifba.Gerenciador_TCC.usuario.interfaces.UsuarioServiceApi;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedAcademicUser {

    private final UsuarioServiceApi usuarioService;

    public AuthenticatedAcademicUser(UsuarioServiceApi usuarioService) {
        this.usuarioService = usuarioService;
    }

    public Usuario require(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new AccessDeniedException("A requisição não contém uma identidade JWT válida");
        }

        String subject = jwtAuthentication.getToken().getSubject();
        if (subject == null || subject.isBlank()) {
            throw new AccessDeniedException("O token não contém um identificador de sujeito válido");
        }

        try {
            return usuarioService.findByIdentitySubject(subject);
        } catch (NotFoundException exception) {
            throw new AccessDeniedException("Identidade sem usuário acadêmico associado");
        }
    }
}
