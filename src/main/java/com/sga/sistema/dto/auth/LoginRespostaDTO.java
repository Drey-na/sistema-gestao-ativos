package com.sga.sistema.dto.auth;

//Responsável por organizar os dados retornados ao usuário

public class LoginRespostaDTO {

    private final String token;
    private final String tipo;
    private final String nome;
    private final String email;
    private final String perfil;

    public LoginRespostaDTO(
            String token,
            String tipo,
            String nome,
            String email,
            String perfil) {
        this.token = token;
        this.tipo = tipo;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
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