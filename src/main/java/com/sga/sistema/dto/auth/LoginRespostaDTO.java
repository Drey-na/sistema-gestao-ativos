package com.sga.sistema.dto.auth;

// Responsável por organizar os dados retornados ao cliente

public class LoginRespostaDTO {

    private String mensagem;
    private String nome;
    private String email;

    public LoginRespostaDTO(String mensagem, String nome, String email) {
        this.mensagem = mensagem;
        this.nome = nome;
        this.email = email;
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }
}