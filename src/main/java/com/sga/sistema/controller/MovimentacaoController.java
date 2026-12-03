package com.sga.sistema.controller;

import com.sga.sistema.dto.movimentacao.MovimentacaoRespostaDTO;
import com.sga.sistema.dto.movimentacao.SolicitacaoMovimentacaoDTO;
import com.sga.sistema.service.movimentacao.MovimentacaoService;
import com.sga.sistema.model.movimentacao.EstadoMovimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.sga.sistema.dto.movimentacao.ReprovarMovimentacaoDTO;

// Recebe solicitações de movimentação de equipamentos, identifica o colaborador pelo token JWT e encaminha os dados ao serviço

@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @PreAuthorize("hasRole('COLABORADOR')")
    @PostMapping
    public ResponseEntity<MovimentacaoRespostaDTO> solicitar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SolicitacaoMovimentacaoDTO dados) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());

        MovimentacaoRespostaDTO resposta =
                movimentacaoService.solicitar(solicitanteId, dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}/aprovar")
    public MovimentacaoRespostaDTO aprovar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long tecnicoId = Long.valueOf(jwt.getSubject());
        return movimentacaoService.aprovar(tecnicoId, id);
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}/reprovar")
    public MovimentacaoRespostaDTO reprovar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ReprovarMovimentacaoDTO dados) {

        Long tecnicoId = Long.valueOf(jwt.getSubject());
        return movimentacaoService.reprovar(
                tecnicoId, id, dados.getMotivo());
    }

    @PreAuthorize("hasRole('TECNICO')")
    @GetMapping
    public Page<MovimentacaoRespostaDTO> listarTodas(
            @RequestParam(required = false) EstadoMovimentacao status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return movimentacaoService.listarTodas(status, pageable);
    }

    @PreAuthorize("hasRole('COLABORADOR')")
    @GetMapping("/minhas")
    public Page<MovimentacaoRespostaDTO> listarMinhas(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());
        Pageable pageable = PageRequest.of(page, size);

        return movimentacaoService.listarMinhas(solicitanteId, pageable);
    }

}