package com.sga.sistema.dto.usuario;

import java.time.LocalDateTime;

import com.sga.sistema.model.PerfilUsuario;

// Responsável por transportar os dados do usuário nas respostas da API
// Define quais informações podem ser disponibilizadas ao cliente

public class UsuarioRespostaDTO {

    private Long id;
    private String nome;
    private String email;
    private PerfilUsuario perfil;
    private LocalDateTime dataCriacao;

    public UsuarioRespostaDTO() {
    }

    public UsuarioRespostaDTO(Long id, String nome, String email, PerfilUsuario perfil, LocalDateTime dataCriacao) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
        this.dataCriacao = dataCriacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }
}