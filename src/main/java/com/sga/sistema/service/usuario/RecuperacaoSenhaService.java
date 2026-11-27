package com.sga.sistema.service.usuario;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.sga.sistema.model.usuario.RecuperacaoSenha;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.repository.RecuperacaoSenhaRepository;
import com.sga.sistema.repository.UsuarioRepository;

// Cria e valida tokens e redefine senhas

@Service
public class RecuperacaoSenhaService {

    private static final SecureRandom GERADOR_ALEATORIO = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final RecuperacaoSenhaRepository recuperacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public RecuperacaoSenhaService(
            UsuarioRepository usuarioRepository,
            RecuperacaoSenhaRepository recuperacaoRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.recuperacaoRepository = recuperacaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void solicitarRecuperacao(String email) {
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            recuperacaoRepository
                    .deleteByUsuario_IdAndUsadoFalse(usuario.getId());

            String codigo = gerarCodigo();

            RecuperacaoSenha recuperacao = new RecuperacaoSenha();
            recuperacao.setUsuario(usuario);
            recuperacao.setTokenHash(calcularHash(codigo));
            recuperacao.setExpiraEm(LocalDateTime.now().plusMinutes(15));

            recuperacaoRepository.save(recuperacao);
            emailService.enviarCodigoRecuperacao(email, codigo);
        });
    }

    @Transactional
    public void redefinirSenha(String codigo, String novaSenha) {
        RecuperacaoSenha recuperacao = recuperacaoRepository
                .findByTokenHashAndUsadoFalseAndExpiraEmAfter(
                        calcularHash(codigo),
                        LocalDateTime.now())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Código inválido ou expirado"));

        Usuario usuario = recuperacao.getUsuario();
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);

        recuperacao.setUsado(true);
        recuperacaoRepository.save(recuperacao);
    }

    private String gerarCodigo() {
        byte[] bytes = new byte[32];
        GERADOR_ALEATORIO.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String calcularHash(String codigo) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(codigo.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("Não foi possível gerar o hash do código", erro);
        }
    }
}