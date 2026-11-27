package com.sga.sistema.dto.equipamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Valida os dados necessários para cadastrar um equipamento

public class EquipamentoCadastroDTO {

    @NotBlank
    @Size(max = 80)
    private String tipo;

    @NotBlank
    @Size(max = 100)
    private String modelo;

    @Size(max = 100)
    private String numeroSerie;

    @Size(max = 150)
    private String fornecedor;

    @Positive
    private Long usuarioAtualId;

    @NotNull
    @Positive
    private Long tecnicoResponsavelId;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Long getUsuarioAtualId() {
        return usuarioAtualId;
    }

    public void setUsuarioAtualId(Long usuarioAtualId) {
        this.usuarioAtualId = usuarioAtualId;
    }

    public Long getTecnicoResponsavelId() {
        return tecnicoResponsavelId;
    }

    public void setTecnicoResponsavelId(Long tecnicoResponsavelId) {
        this.tecnicoResponsavelId = tecnicoResponsavelId;
    }
}