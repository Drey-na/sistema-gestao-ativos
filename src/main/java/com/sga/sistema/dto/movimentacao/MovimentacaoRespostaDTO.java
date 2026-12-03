package com.sga.sistema.dto.movimentacao;

import java.time.LocalDateTime;

import com.sga.sistema.model.movimentacao.EstadoMovimentacao;
import com.sga.sistema.model.movimentacao.TipoMovimentacao;

// Retorna os dados da solicitação sem expor as entidades relacionadas

public class MovimentacaoRespostaDTO {

    private final Long id;
    private final Long equipamentoId;
    private final Long solicitanteId;
    private final Long usuarioDestinoId;
    private final Long tecnicoAprovadorId;
    private final TipoMovimentacao tipo;
    private final EstadoMovimentacao statusAprovacao;
    private final String justificativa;
    private final String motivoReprovacao;
    private final LocalDateTime criadoEm;
    private final LocalDateTime decididoEm;

    public MovimentacaoRespostaDTO(
            Long id,
            Long equipamentoId,
            Long solicitanteId,
            Long usuarioDestinoId,
            Long tecnicoAprovadorId,
            TipoMovimentacao tipo,
            EstadoMovimentacao statusAprovacao,
            String justificativa,
            String motivoReprovacao,
            LocalDateTime criadoEm,
            LocalDateTime decididoEm) {
        this.id = id;
        this.equipamentoId = equipamentoId;
        this.solicitanteId = solicitanteId;
        this.usuarioDestinoId = usuarioDestinoId;
        this.tecnicoAprovadorId = tecnicoAprovadorId;
        this.tipo = tipo;
        this.statusAprovacao = statusAprovacao;
        this.justificativa = justificativa;
        this.motivoReprovacao = motivoReprovacao;
        this.criadoEm = criadoEm;
        this.decididoEm = decididoEm;
    }

    public Long getId() {
        return id;
    }

    public Long getEquipamentoId() {
        return equipamentoId;
    }

    public Long getSolicitanteId() {
        return solicitanteId;
    }

    public Long getUsuarioDestinoId() {
        return usuarioDestinoId;
    }

    public Long getTecnicoAprovadorId() {
        return tecnicoAprovadorId;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public EstadoMovimentacao getStatusAprovacao() {
        return statusAprovacao;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public String getMotivoReprovacao() {
        return motivoReprovacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getDecididoEm() {
        return decididoEm;
    }
}