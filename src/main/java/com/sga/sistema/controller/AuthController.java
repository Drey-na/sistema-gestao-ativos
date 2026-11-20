package com.sga.sistema.controller;

import com.sga.sistema.dto.auth.LoginDTO;
import com.sga.sistema.dto.auth.LoginRespostaDTO;
import com.sga.sistema.service.AuthService;
import org.springframework.web.bind.annotation.*;

// Controlador responsável por receber as requisições de autenticação dos usuários, como o login no sistema

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginRespostaDTO login(@RequestBody LoginDTO dados) {
        return authService.login(dados);
    }
}
