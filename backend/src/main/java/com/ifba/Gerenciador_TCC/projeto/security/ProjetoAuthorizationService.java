package com.ifba.Gerenciador_TCC.projeto.security;

import java.util.Optional;

import com.ifba.Gerenciador_TCC.projeto.domain.entity.Projeto;
import com.ifba.Gerenciador_TCC.projeto.repository.ProjetoRepository;
import com.ifba.Gerenciador_TCC.security.AuthenticatedAcademicUser;
import com.ifba.Gerenciador_TCC.tipoenum.TipoUsuario;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("projetoAuthorization")
public class ProjetoAuthorizationService {

    private final AuthenticatedAcademicUser authenticatedAcademicUser;
    private final ProjetoRepository projetoRepository;

    public ProjetoAuthorizationService(
            AuthenticatedAcademicUser authenticatedAcademicUser,
            ProjetoRepository projetoRepository) {
        this.authenticatedAcademicUser = authenticatedAcademicUser;
        this.projetoRepository = projetoRepository;
    }

    public boolean podeConsultarProjeto(Authentication authentication, Long projetoId) {
        Optional<Usuario> usuario = currentUser(authentication);
        if (usuario.isEmpty()) {
            return false;
        }
        if (isCoordinator(usuario.get())) {
            return true;
        }

        Optional<Projeto> projeto = projetoRepository.findById(projetoId);
        return projeto.filter(value -> isLinked(usuario.get(), value)).isPresent();
    }

    public boolean podeConsultarComoOrientador(Authentication authentication, Long orientadorId) {
        Optional<Usuario> usuario = currentUser(authentication);
        return usuario.filter(value -> isCoordinator(value)
                || (value.getTipoUsuario() == TipoUsuario.ORIENTADOR
                && value.getId().equals(orientadorId))).isPresent();
    }

    public boolean podeConsultarComoOrientando(Authentication authentication, Long orientandoId) {
        Optional<Usuario> usuario = currentUser(authentication);
        return usuario.filter(value -> isCoordinator(value)
                || (value.getTipoUsuario() == TipoUsuario.ORIENTANDO
                && value.getId().equals(orientandoId))).isPresent();
    }

    private Optional<Usuario> currentUser(Authentication authentication) {
        try {
            return Optional.of(authenticatedAcademicUser.require(authentication));
        } catch (AccessDeniedException exception) {
            return Optional.empty();
        }
    }

    private static boolean isCoordinator(Usuario usuario) {
        return usuario.getTipoUsuario() == TipoUsuario.COORDENADOR;
    }

    private static boolean isLinked(Usuario usuario, Projeto projeto) {
        Long usuarioId = usuario.getId();
        return projeto.getOrientadorId().getId().equals(usuarioId)
                || projeto.getOrientandoId().getId().equals(usuarioId);
    }
}
