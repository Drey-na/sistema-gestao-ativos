package com.sga.sistema.dto.auditoria;

import java.time.Instant;

// Representa uma versão auditada de um equipamento para consulta pela API

public class EquipamentoAuditoriaDTO {

    private final Long equipamentoId;
    private final Number revisao;
    private final String tipoAlteracao;
    private final Instant dataHora;
    private final Long alteradoPorId;
    private final String tipo;
    private final String modelo;
    private final String numeroSerie;
    private final String fornecedor;
    private final String estadoAtual;
    private final Long tecnicoResponsavelId;
    private final Long usuarioAtualId;

    public EquipamentoAuditoriaDTO(
            Long equipamentoId,
            Number revisao,
            String tipoAlteracao,
            Instant dataHora,
            Long alteradoPorId,
            String tipo,
            String modelo,
            String numeroSerie,
            String fornecedor,
            String estadoAtual,
            Long tecnicoResponsavelId,
            Long usuarioAtualId) {
        this.equipamentoId = equipamentoId;
        this.revisao = revisao;
        this.tipoAlteracao = tipoAlteracao;
        this.dataHora = dataHora;
        this.alteradoPorId = alteradoPorId;
        this.tipo = tipo;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.fornecedor = fornecedor;
        this.estadoAtual = estadoAtual;
        this.tecnicoResponsavelId = tecnicoResponsavelId;
        this.usuarioAtualId = usuarioAtualId;
    }

    public Long getEquipamentoId() { return equipamentoId; }
    public Number getRevisao() { return revisao; }
    public String getTipoAlteracao() { return tipoAlteracao; }
    public Instant getDataHora() { return dataHora; }
    public Long getAlteradoPorId() { return alteradoPorId; }
    public String getTipo() { return tipo; }
    public String getModelo() { return modelo; }
    public String getNumeroSerie() { return numeroSerie; }
    public String getFornecedor() { return fornecedor; }
    public String getEstadoAtual() { return estadoAtual; }
    public Long getTecnicoResponsavelId() { return tecnicoResponsavelId; }
    public Long getUsuarioAtualId() { return usuarioAtualId; }
}