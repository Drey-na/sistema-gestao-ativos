package com.sga.sistema.dto.movimentacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Recebe o motivo informado pelo técnico ao reprovar uma solicitação

public class ReprovarMovimentacaoDTO {

    @NotBlank
    @Size(max = 500)
    private String motivo;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}