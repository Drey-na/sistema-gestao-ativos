package com.sga.sistema.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sga.sistema.model.usuario.RecuperacaoSenha;

// acessa os pedidos de recuperação no banco.

@Repository
public interface RecuperacaoSenhaRepository
        extends JpaRepository<RecuperacaoSenha, Long> {

    Optional<RecuperacaoSenha>
    findByTokenHashAndUsadoFalseAndExpiraEmAfter(
            String tokenHash,
            LocalDateTime agora);

    void deleteByUsuario_IdAndUsadoFalse(Long usuarioId);

    void deleteByUsuario_Id(Long usuarioId);
}