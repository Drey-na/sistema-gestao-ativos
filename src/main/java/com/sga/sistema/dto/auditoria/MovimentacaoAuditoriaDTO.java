package com.sga.sistema.dto.auditoria;

import java.time.Instant;
import java.time.LocalDateTime;

// Representa uma versão auditada de uma movimentação para consulta pela API

public class MovimentacaoAuditoriaDTO {

    private final Long movimentacaoId;
    private final Number revisao;
    private final String tipoAlteracao;
    private final Instant dataHora;
    private final Long alteradoPorId;
    private final Long equipamentoId;
    private final Long solicitanteId;
    private final Long usuarioDestinoId;
    private final Long tecnicoAprovadorId;
    private final String tipo;
    private final String statusAprovacao;
    private final String justificativa;
    private final String motivoReprovacao;
    private final LocalDateTime criadoEm;
    private final LocalDateTime decididoEm;

    public MovimentacaoAuditoriaDTO(
            Long movimentacaoId,
            Number revisao,
            String tipoAlteracao,
            Instant dataHora,
            Long alteradoPorId,
            Long equipamentoId,
            Long solicitanteId,
            Long usuarioDestinoId,
            Long tecnicoAprovadorId,
            String tipo,
            String statusAprovacao,
            String justificativa,
            String motivoReprovacao,
            LocalDateTime criadoEm,
            LocalDateTime decididoEm) {
        this.movimentacaoId = movimentacaoId;
        this.revisao = revisao;
        this.tipoAlteracao = tipoAlteracao;
        this.dataHora = dataHora;
        this.alteradoPorId = alteradoPorId;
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

    public Long getMovimentacaoId() { return movimentacaoId; }
    public Number getRevisao() { return revisao; }
    public String getTipoAlteracao() { return tipoAlteracao; }
    public Instant getDataHora() { return dataHora; }
    public Long getAlteradoPorId() { return alteradoPorId; }
    public Long getEquipamentoId() { return equipamentoId; }
    public Long getSolicitanteId() { return solicitanteId; }
    public Long getUsuarioDestinoId() { return usuarioDestinoId; }
    public Long getTecnicoAprovadorId() { return tecnicoAprovadorId; }
    public String getTipo() { return tipo; }
    public String getStatusAprovacao() { return statusAprovacao; }
    public String getJustificativa() { return justificativa; }
    public String getMotivoReprovacao() { return motivoReprovacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getDecididoEm() { return decididoEm; }
}