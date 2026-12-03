package com.sga.sistema.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sga.sistema.model.movimentacao.EstadoMovimentacao;
import com.sga.sistema.model.movimentacao.Movimentacao;
import com.sga.sistema.model.movimentacao.TipoMovimentacao;

// Permite persistir e consultar as solicitações de movimentação

public interface MovimentacaoRepository
        extends JpaRepository<Movimentacao, Long> {

    Page<Movimentacao> findBySolicitante_Id(Long solicitanteId, Pageable pageable);

    Page<Movimentacao> findByStatusAprovacao(
        EstadoMovimentacao statusAprovacao,
        Pageable pageable);

    boolean existsByEquipamento_IdAndSolicitante_IdAndTipoAndStatusAprovacao(
            Long equipamentoId,
            Long solicitanteId,
            TipoMovimentacao tipo,
            EstadoMovimentacao statusAprovacao);
}