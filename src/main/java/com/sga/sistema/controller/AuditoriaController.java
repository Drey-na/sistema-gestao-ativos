package com.sga.sistema.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sga.sistema.dto.auditoria.UsuarioAuditoriaDTO;
import com.sga.sistema.service.auditoria.AuditoriaService;
import com.sga.sistema.dto.auditoria.EquipamentoAuditoriaDTO;
import com.sga.sistema.dto.auditoria.MovimentacaoAuditoriaDTO;

// Disponibiliza consultas de auditoria para usuários com perfil técnico

@RestController
@RequestMapping("/auditoria")
@PreAuthorize("hasRole('TECNICO')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/usuarios/{id}")
    public List<UsuarioAuditoriaDTO> historicoUsuario(@PathVariable Long id) {
        return auditoriaService.historicoUsuario(id);
    }

    @GetMapping("/equipamentos/{id}")
    public List<EquipamentoAuditoriaDTO> historicoEquipamento(@PathVariable Long id) {
        return auditoriaService.historicoEquipamento(id);
    }

    @GetMapping("/movimentacoes/{id}")
    public List<MovimentacaoAuditoriaDTO> historicoMovimentacao(@PathVariable Long id) {
        return auditoriaService.historicoMovimentacao(id);
    }
}