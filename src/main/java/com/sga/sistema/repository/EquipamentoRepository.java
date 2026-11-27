package com.sga.sistema.repository;

import com.sga.sistema.model.equipamento.Equipamento;
import com.sga.sistema.model.equipamento.EstadoEquipamento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Consulta equipamentos, verifica números de série e aplica filtros paginados

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    boolean existsByNumeroSerie(String numeroSerie);
    boolean existsByTecnicoResponsavel_Id(Long usuarioId);
    boolean existsByNumeroSerieAndIdNot(String numeroSerie, Long id);
    List<Equipamento> findAllByUsuarioAtual_Id(Long usuarioId);
   
    @Query("""
        SELECT e FROM Equipamento e
        WHERE LOWER(e.tipo) LIKE CONCAT('%', :tipo, '%')
          AND LOWER(e.modelo) LIKE CONCAT('%', :modelo, '%')
          AND LOWER(COALESCE(e.numeroSerie, ''))
                LIKE CONCAT('%', :numeroSerie, '%')
          AND (:estado IS NULL OR e.estadoAtual = :estado)
        """)
    Page<Equipamento> buscarComFiltros(
            @Param("tipo") String tipo,
            @Param("modelo") String modelo,
            @Param("numeroSerie") String numeroSerie,
            @Param("estado") EstadoEquipamento estado,
            Pageable pageable);

    @Query("""
        SELECT e FROM Equipamento e
        WHERE LOWER(e.tipo) LIKE CONCAT('%', :tipo, '%')
          AND LOWER(e.modelo) LIKE CONCAT('%', :modelo, '%')
          AND LOWER(COALESCE(e.numeroSerie, ''))
                LIKE CONCAT('%', :numeroSerie, '%')
          AND (:estado IS NULL OR e.estadoAtual = :estado)
          AND e.usuarioAtual.id = :usuarioAtualId
        """)
    Page<Equipamento> buscarDoUsuarioAtualComFiltros(
            @Param("usuarioAtualId") Long usuarioAtualId,
            @Param("tipo") String tipo,
            @Param("modelo") String modelo,
            @Param("numeroSerie") String numeroSerie,
            @Param("estado") EstadoEquipamento estado,
            Pageable pageable);
}