package com.sga.sistema.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sga.sistema.dto.auth.LoginDTO;
import com.sga.sistema.dto.auth.LoginRespostaDTO;
import com.sga.sistema.dto.auth.RedefinirSenhaDTO;
import com.sga.sistema.dto.auth.SolicitarRecuperacaoSenhaDTO;
import com.sga.sistema.service.usuario.AuthService;
import com.sga.sistema.service.usuario.RecuperacaoSenhaService;

import jakarta.validation.Valid;

// Controlador responsável por receber as requisições de autenticação dos usuários, como o login no sistema

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public AuthController(
            AuthService authService,
            RecuperacaoSenhaService recuperacaoSenhaService) {
        this.authService = authService;
        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespostaDTO> login(
            @Valid @RequestBody LoginDTO dados) {
        return ResponseEntity.ok(authService.login(dados));
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<Map<String, String>> solicitarRecuperacao(
            @Valid @RequestBody SolicitarRecuperacaoSenhaDTO dados) {

        recuperacaoSenhaService.solicitarRecuperacao(dados.getEmail());

        return ResponseEntity.accepted().body(Map.of(
                "mensagem",
                "Se o e-mail estiver cadastrado, enviaremos um código de recuperação."));
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(
            @Valid @RequestBody RedefinirSenhaDTO dados) {

        recuperacaoSenhaService.redefinirSenha(
                dados.getCodigo(),
                dados.getNovaSenha());

        return ResponseEntity.noContent().build();
    }
}
