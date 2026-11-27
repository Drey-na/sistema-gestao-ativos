package com.sga.sistema.dto.equipamento;

import java.time.LocalDateTime;

import com.sga.sistema.model.equipamento.EstadoEquipamento;

// Define os dados de equipamento que a API pode retornar sem expor entidades relacionadas

public class EquipamentoRespostaDTO {

    private final Long id;
    private final String tipo;
    private final String modelo;
    private final String numeroSerie;
    private final String fornecedor;
    private final EstadoEquipamento estadoAtual;
    private final Long tecnicoResponsavelId;
    private final String tecnicoResponsavelNome;
    private final Long usuarioAtualId;
    private final String usuarioAtualNome;
    private final LocalDateTime criadoEm;

    public EquipamentoRespostaDTO(
            Long id,
            String tipo,
            String modelo,
            String numeroSerie,
            String fornecedor,
            EstadoEquipamento estadoAtual,
            Long tecnicoResponsavelId,
            String tecnicoResponsavelNome,
            Long usuarioAtualId,
            String usuarioAtualNome,
            LocalDateTime criadoEm) {
        this.id = id;
        this.tipo = tipo;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.fornecedor = fornecedor;
        this.estadoAtual = estadoAtual;
        this.tecnicoResponsavelId = tecnicoResponsavelId;
        this.tecnicoResponsavelNome = tecnicoResponsavelNome;
        this.usuarioAtualId = usuarioAtualId;
        this.usuarioAtualNome = usuarioAtualNome;
        this.criadoEm = criadoEm;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getModelo() {
        return modelo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public EstadoEquipamento getEstadoAtual() {
        return estadoAtual;
    }

    public Long getTecnicoResponsavelId() {
        return tecnicoResponsavelId;
    }

    public String getTecnicoResponsavelNome() {
        return tecnicoResponsavelNome;
    }

    public Long getUsuarioAtualId() {
        return usuarioAtualId;
    }

    public String getUsuarioAtualNome() {
        return usuarioAtualNome;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}