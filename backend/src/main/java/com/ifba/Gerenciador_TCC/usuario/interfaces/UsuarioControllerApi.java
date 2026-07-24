package com.ifba.Gerenciador_TCC.usuario.interfaces;

import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface UsuarioControllerApi {
    ResponseEntity<Usuario> findAuthenticatedUser(Authentication authentication);

    public ResponseEntity<List<Usuario>> getAllUsuarios();
}
