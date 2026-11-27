package com.sga.sistema.dto.equipamento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Recebe o colaborador que ficará responsável pelo equipamento

public class EquipamentoUsuarioAtualDTO {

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