package com.sga.sistema.config;

import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Cria o primeiro usuário técnico se ainda não existir um no banco

@Component
public class TecnicoInicializador implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String nome;
    private final String email;
    private final String senha;

    public TecnicoInicializador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${security.bootstrap.tecnico.nome:}") String nome,
            @Value("${security.bootstrap.tecnico.email:}") String email,
            @Value("${security.bootstrap.tecnico.senha:}") String senha) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.existsByPerfil(PerfilUsuario.TECNICO)) {
            return;
        }

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "Não existe usuário TECNICO. Defina as variáveis "
                    + "BOOTSTRAP_TECNICO_NOME, BOOTSTRAP_TECNICO_EMAIL "
                    + "e BOOTSTRAP_TECNICO_SENHA.");
        }

        String emailNormalizado = email.trim();

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new IllegalStateException(
                    "O e-mail configurado para o técnico inicial "
                    + "já está cadastrado com outro perfil.");
        }

        Usuario tecnico = new Usuario();
        tecnico.setNome(nome.trim());
        tecnico.setEmail(emailNormalizado);
        tecnico.setSenha(passwordEncoder.encode(senha));
        tecnico.setPerfil(PerfilUsuario.TECNICO);

        usuarioRepository.save(tecnico);
    }
}