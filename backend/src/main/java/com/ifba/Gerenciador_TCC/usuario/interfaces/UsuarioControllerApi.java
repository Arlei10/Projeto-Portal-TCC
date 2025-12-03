package com.ifba.Gerenciador_TCC.usuario.interfaces;

import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UsuarioControllerApi {
    public ResponseEntity<List<Usuario>> getAllUsuarios();
}
