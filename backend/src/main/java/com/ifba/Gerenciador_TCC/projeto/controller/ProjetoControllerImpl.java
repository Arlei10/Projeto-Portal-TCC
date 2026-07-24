package com.ifba.Gerenciador_TCC.projeto.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifba.Gerenciador_TCC.projeto.domain.dto.InfoProjetoDTO;
import com.ifba.Gerenciador_TCC.projeto.domain.dto.ProjetoDTO;
import com.ifba.Gerenciador_TCC.projeto.domain.entity.Projeto;
import com.ifba.Gerenciador_TCC.projeto.interfaces.ProjetoController;
import com.ifba.Gerenciador_TCC.projeto.interfaces.ProjetoService;
import com.ifba.Gerenciador_TCC.security.AuthenticatedAcademicUser;

@RestController
@RequestMapping("/api/projetos")
public class ProjetoControllerImpl implements ProjetoController {

    @Autowired
    private ProjetoService projetoService;

    @Autowired
    private AuthenticatedAcademicUser authenticatedAcademicUser;

    @GetMapping("/me")
    public ResponseEntity<List<ProjetoDTO>> listarMeusProjetos(Authentication authentication) {
        return ResponseEntity.ok(projetoService.listarProjetosVinculados(
                authenticatedAcademicUser.require(authentication)));
    }

    @GetMapping("/me/info")
    public ResponseEntity<List<InfoProjetoDTO>> listarInformacoesMeusProjetos(Authentication authentication) {
        return ResponseEntity.ok(projetoService.listarInformacoesProjetosVinculados(
                authenticatedAcademicUser.require(authentication)));
    }

    @PreAuthorize("@projetoAuthorization.podeConsultarComoOrientando(authentication, #id)")
    @GetMapping("/info-projeto-orientando/{id}")
    public ResponseEntity<InfoProjetoDTO> buscarInfoProjetoPorOrientando(@PathVariable Long id){
        return ResponseEntity.ok(projetoService.buscarInfoProjetoPorOrientando(id));
    }

    @PreAuthorize("@projetoAuthorization.podeConsultarComoOrientador(authentication, #id)")
    @GetMapping("/info-projeto-orientador/{id}")
    public ResponseEntity<List<InfoProjetoDTO>> buscarInfoProjetoPorOrientador(@PathVariable Long id){
        return ResponseEntity.ok(projetoService.buscarInfoProjetoPorOrientador(id));
    }

    @PreAuthorize("@projetoAuthorization.podeConsultarComoOrientador(authentication, #id)")
    @Override
    @GetMapping("/orientador/{id}")
    public ResponseEntity<List<ProjetoDTO>> listarProjetosPorOrientador(@PathVariable Long id) {
        List<ProjetoDTO> projetos = projetoService.listarProjetosPorOrientador(id);
        return ResponseEntity.ok(projetos);
    }

    @Override
    @PreAuthorize("@projetoAuthorization.podeConsultarProjeto(authentication, #id)")
    @GetMapping("/{id}")
    public ResponseEntity<Projeto> findById(@PathVariable Long id) {
        Optional<Projeto> projeto = Optional.ofNullable(projetoService.findById(id));
        return projeto.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
