package com.sga.sistema.dto.equipamento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Recebe o ID do colaborador que receberá a atribuição inicial do equipamento

public class EquipamentoAlocacaoInicialDTO {

    @NotNull
    @Positive
    private Long usuarioId;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }
}