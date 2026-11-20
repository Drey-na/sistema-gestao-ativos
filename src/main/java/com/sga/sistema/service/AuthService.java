package com.sga.sistema.service;

import com.sga.sistema.dto.auth.LoginDTO;
import com.sga.sistema.dto.auth.LoginRespostaDTO;
import com.sga.sistema.model.Usuario;
import com.sga.sistema.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//Responsável por realizar a autenticação dos usuários do sistema

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginRespostaDTO login(LoginDTO dados) {
        Usuario usuario = usuarioRepository
                .findByEmail(dados.getEmail()).orElseThrow(() -> new RuntimeException("Credenciais inválidas"));

        boolean senhaCorreta = passwordEncoder.matches(dados.getSenha(), usuario.getSenha());

        if (!senhaCorreta) {
            throw new RuntimeException("Credenciais inválidas");
        }

        return new LoginRespostaDTO("Login realizado com sucesso!",usuario.getNome(), usuario.getEmail());
    }
}