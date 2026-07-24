package com.ifba.Gerenciador_TCC.usuario.controller;

import com.ifba.Gerenciador_TCC.tarefa.domain.dto.TarefaAgendaDTO;
import com.ifba.Gerenciador_TCC.tarefa.service.TarefaService;
import com.ifba.Gerenciador_TCC.usuario.domain.dto.UsuarioDTO;
import com.ifba.Gerenciador_TCC.usuario.interfaces.UsuarioControllerApi;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import com.ifba.Gerenciador_TCC.usuario.service.UsuarioService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.ifba.Gerenciador_TCC.security.AuthenticatedAcademicUser;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController implements UsuarioControllerApi {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private TarefaService tarefaService;

    @Autowired
    private AuthenticatedAcademicUser authenticatedAcademicUser;

    @GetMapping("/me")
    public ResponseEntity<Usuario> findAuthenticatedUser(Authentication authentication) {
        return ResponseEntity.ok(authenticatedAcademicUser.require(authentication));
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> getAllUsuarios() {
        List<Usuario> usuarios = usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping
    public ResponseEntity<Usuario> create(@RequestBody UsuarioDTO usuarioDTO){
        return ResponseEntity.ok(usuarioService.create(usuarioDTO));
    }

    @PutMapping
    public ResponseEntity<Usuario> update(@RequestBody UsuarioDTO usuarioDTO){
        return ResponseEntity.ok(usuarioService.update(usuarioDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable Long id){
        usuarioService.delete(id);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id){
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @GetMapping("/dados/{id}")
    public ResponseEntity<?> findAllDataById(@PathVariable Long id){
        return usuarioService.findAllDataById(id);
    }
}
