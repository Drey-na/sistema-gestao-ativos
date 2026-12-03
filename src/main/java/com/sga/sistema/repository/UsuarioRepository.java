package com.sga.sistema.repository;

import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

//Serve para fazer a conexão backend com o banco de dados e adiciona funções automaticas

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPerfil(PerfilUsuario perfil);

    @Query("""
        SELECT u FROM Usuario u
        WHERE LOWER(u.nome) LIKE LOWER(
            CONCAT('%', COALESCE(CAST(:nome AS string), ''), '%')
        )
        AND LOWER(u.email) LIKE LOWER(
            CONCAT('%', COALESCE(CAST(:email AS string), ''), '%')
        )
        AND (:perfil IS NULL OR u.perfil = :perfil)
        """)
    Page<Usuario> buscarComFiltros(
            @Param("nome") String nome,
            @Param("email") String email,
            @Param("perfil") PerfilUsuario perfil,
            Pageable pageable
    );

}