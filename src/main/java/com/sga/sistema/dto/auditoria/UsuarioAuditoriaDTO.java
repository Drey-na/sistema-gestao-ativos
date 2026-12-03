package com.sga.sistema.dto.auditoria;

import java.time.Instant;

// Representa uma versão auditada do usuário para consulta pela API

public class UsuarioAuditoriaDTO {

    private final Long usuarioId;
    private final Number revisao;
    private final String tipoAlteracao;
    private final Instant dataHora;
    private final Long alteradoPorId;
    private final String nome;
    private final String email;
    private final String perfil;

    public UsuarioAuditoriaDTO(
            Long usuarioId,
            Number revisao,
            String tipoAlteracao,
            Instant dataHora,
            Long alteradoPorId,
            String nome,
            String email,
            String perfil) {
        this.usuarioId = usuarioId;
        this.revisao = revisao;
        this.tipoAlteracao = tipoAlteracao;
        this.dataHora = dataHora;
        this.alteradoPorId = alteradoPorId;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Number getRevisao() {
        return revisao;
    }

    public String getTipoAlteracao() {
        return tipoAlteracao;
    }

    public Instant getDataHora() {
        return dataHora;
    }

    public Long getAlteradoPorId() {
        return alteradoPorId;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getPerfil() {
        return perfil;
    }
}