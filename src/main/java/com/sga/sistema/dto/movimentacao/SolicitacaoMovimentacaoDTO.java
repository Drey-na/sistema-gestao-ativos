package com.sga.sistema.dto.movimentacao;

import com.sga.sistema.model.movimentacao.TipoMovimentacao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Recebe os dados necessários para solicitar uma movimentação de equipamento

public class SolicitacaoMovimentacaoDTO {

    @NotNull
    @Positive
    private Long equipamentoId;

    @NotNull
    private TipoMovimentacao tipo;

    // Usado somente quando o tipo da solicitação for TRANSFERENCIA.
    @Positive
    private Long usuarioDestinoId;

    @Size(max = 500)
    private String justificativa;

    public Long getEquipamentoId() {
        return equipamentoId;
    }

    public void setEquipamentoId(Long equipamentoId) {
        this.equipamentoId = equipamentoId;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
    }

    public Long getUsuarioDestinoId() {
        return usuarioDestinoId;
    }

    public void setUsuarioDestinoId(Long usuarioDestinoId) {
        this.usuarioDestinoId = usuarioDestinoId;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }
}