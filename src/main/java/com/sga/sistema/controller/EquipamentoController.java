package com.sga.sistema.controller;

import com.sga.sistema.dto.equipamento.EquipamentoAtualizacaoDTO;
import com.sga.sistema.dto.equipamento.EquipamentoCadastroDTO;
import com.sga.sistema.dto.equipamento.EquipamentoRespostaDTO;
import com.sga.sistema.dto.equipamento.EquipamentoAlocacaoInicialDTO;
import com.sga.sistema.dto.equipamento.EquipamentoUsuarioAtualDTO;
import com.sga.sistema.model.equipamento.EstadoEquipamento;
import com.sga.sistema.service.equipamento.EquipamentoService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

// Recebe as requisições da API para cadastro, consulta e atualização de equipamentos

@RestController
@RequestMapping("/equipamentos")
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    public EquipamentoController(EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PostMapping
    public ResponseEntity<EquipamentoRespostaDTO> cadastrar(
            @Valid @RequestBody EquipamentoCadastroDTO dados) {

        EquipamentoRespostaDTO resposta = equipamentoService.cadastrar(dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PreAuthorize("hasAnyRole('TECNICO', 'COLABORADOR')")
    @GetMapping
    public Page<EquipamentoRespostaDTO> listar(
            Authentication authentication,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) String numeroSerie,
            @RequestParam(required = false) EstadoEquipamento estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (isTecnico(authentication)) {
            return equipamentoService.listar(
                    tipo, modelo, numeroSerie, estado, pageable);
        }

        Long usuarioId = Long.valueOf(jwt.getSubject());

        return equipamentoService.listarDoUsuarioAtual(
                usuarioId, tipo, modelo, numeroSerie, estado, pageable);
    }

    @PreAuthorize("hasAnyRole('TECNICO', 'COLABORADOR')")
    @GetMapping("/{id}")
    public EquipamentoRespostaDTO buscarPorId(
            @PathVariable Long id,
            Authentication authentication,
            @AuthenticationPrincipal Jwt jwt) {

        if (isTecnico(authentication)) {
            return equipamentoService.buscarPorId(id);
        }

        Long usuarioId = Long.valueOf(jwt.getSubject());

        return equipamentoService.buscarPorIdDoUsuarioAtual(id, usuarioId);
    }

    private boolean isTecnico(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(autoridade ->
                        "ROLE_TECNICO".equals(autoridade.getAuthority()));
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}")
    public EquipamentoRespostaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoAtualizacaoDTO dados) {

        return equipamentoService.atualizar(id, dados);
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}/alocacao-inicial")
    public EquipamentoRespostaDTO alocarInicial(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoAlocacaoInicialDTO dados) {

        return equipamentoService.alocarInicial(id, dados.getUsuarioId());
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}/usuario-atual")
    public EquipamentoRespostaDTO alterarUsuarioAtual(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoUsuarioAtualDTO dados) {

        return equipamentoService.alterarUsuarioAtual(id, dados.getUsuarioId());
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PutMapping("/{id}/liberar")
    public EquipamentoRespostaDTO liberar(@PathVariable Long id) {
        return equipamentoService.liberar(id);
    }

    @PreAuthorize("hasRole('TECNICO')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        equipamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}