package com.sga.sistema.service.auditoria;

import java.time.Instant;
import java.util.List;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sga.sistema.dto.auditoria.UsuarioAuditoriaDTO;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.auditoria.RevisaoAuditoria;
import com.sga.sistema.dto.auditoria.EquipamentoAuditoriaDTO;
import com.sga.sistema.model.equipamento.Equipamento;
import com.sga.sistema.dto.auditoria.MovimentacaoAuditoriaDTO;
import com.sga.sistema.model.movimentacao.Movimentacao;

import jakarta.persistence.EntityManager;

// Consulta as revisões dos usuários registradas pelo Hibernate Envers

@Service
public class AuditoriaService {

    private final EntityManager entityManager;

    public AuditoriaService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<UsuarioAuditoriaDTO> historicoUsuario(Long usuarioId) {
        AuditReader leitor = AuditReaderFactory.get(entityManager);

        List<Object[]> revisoes = leitor.createQuery()
                .forRevisionsOfEntity(Usuario.class, false, true)
                .add(AuditEntity.id().eq(usuarioId))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        return revisoes.stream()
                .map(this::converterParaDTO)
                .toList();
    }

    private UsuarioAuditoriaDTO converterParaDTO(Object[] resultado) {
        Usuario usuario = (Usuario) resultado[0];
        RevisaoAuditoria revisao = (RevisaoAuditoria) resultado[1];
        RevisionType tipo = (RevisionType) resultado[2];

        String tipoAlteracao = switch (tipo) {
            case ADD -> "CRIACAO";
            case MOD -> "ALTERACAO";
            case DEL -> "EXCLUSAO";
        };

        return new UsuarioAuditoriaDTO(
                usuario.getId(),
                (Number) revisao.getId(),
                tipoAlteracao,
                Instant.ofEpochMilli(revisao.getInstante()),
                revisao.getUsuarioId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil() == null
                        ? null
                        : usuario.getPerfil().name()
        );
    }


    @Transactional(readOnly = true)
    public List<EquipamentoAuditoriaDTO> historicoEquipamento(Long equipamentoId) {
        AuditReader leitor = AuditReaderFactory.get(entityManager);

        List<Object[]> revisoes = leitor.createQuery()
                .forRevisionsOfEntity(Equipamento.class, false, true)
                .add(AuditEntity.id().eq(equipamentoId))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        return revisoes.stream()
                .map(this::converterEquipamentoParaDTO)
                .toList();
    }

    private EquipamentoAuditoriaDTO converterEquipamentoParaDTO(Object[] resultado) {
        Equipamento equipamento = (Equipamento) resultado[0];
        RevisaoAuditoria revisao = (RevisaoAuditoria) resultado[1];
        RevisionType tipo = (RevisionType) resultado[2];

        String tipoAlteracao = switch (tipo) {
            case ADD -> "CRIACAO";
            case MOD -> "ALTERACAO";
            case DEL -> "EXCLUSAO";
        };

        Usuario tecnico = equipamento.getTecnicoResponsavel();
        Usuario usuarioAtual = equipamento.getUsuarioAtual();

        return new EquipamentoAuditoriaDTO(
                equipamento.getId(),
                (Number) revisao.getId(),
                tipoAlteracao,
                Instant.ofEpochMilli(revisao.getInstante()),
                revisao.getUsuarioId(),
                equipamento.getTipo(),
                equipamento.getModelo(),
                equipamento.getNumeroSerie(),
                equipamento.getFornecedor(),
                equipamento.getEstadoAtual() == null
                        ? null
                        : equipamento.getEstadoAtual().name(),
                tecnico == null ? null : tecnico.getId(),
                usuarioAtual == null ? null : usuarioAtual.getId()
        );
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoAuditoriaDTO> historicoMovimentacao(Long movimentacaoId) {
        AuditReader leitor = AuditReaderFactory.get(entityManager);

        List<Object[]> revisoes = leitor.createQuery()
                .forRevisionsOfEntity(Movimentacao.class, false, true)
                .add(AuditEntity.id().eq(movimentacaoId))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        return revisoes.stream()
                .map(this::converterMovimentacaoParaDTO)
                .toList();
    }

    private MovimentacaoAuditoriaDTO converterMovimentacaoParaDTO(Object[] resultado) {
        Movimentacao movimentacao = (Movimentacao) resultado[0];
        RevisaoAuditoria revisao = (RevisaoAuditoria) resultado[1];
        RevisionType tipoRevisao = (RevisionType) resultado[2];

        String tipoAlteracao = switch (tipoRevisao) {
            case ADD -> "CRIACAO";
            case MOD -> "ALTERACAO";
            case DEL -> "EXCLUSAO";
        };

        return new MovimentacaoAuditoriaDTO(
                movimentacao.getId(),
                (Number) revisao.getId(),
                tipoAlteracao,
                Instant.ofEpochMilli(revisao.getInstante()),
                revisao.getUsuarioId(),
                movimentacao.getEquipamento() == null
                        ? null : movimentacao.getEquipamento().getId(),
                movimentacao.getSolicitante() == null
                        ? null : movimentacao.getSolicitante().getId(),
                movimentacao.getUsuarioDestino() == null
                        ? null : movimentacao.getUsuarioDestino().getId(),
                movimentacao.getTecnicoAprovador() == null
                        ? null : movimentacao.getTecnicoAprovador().getId(),
                movimentacao.getTipo() == null
                        ? null : movimentacao.getTipo().name(),
                movimentacao.getStatusAprovacao() == null
                        ? null : movimentacao.getStatusAprovacao().name(),
                movimentacao.getJustificativa(),
                movimentacao.getMotivoReprovacao(),
                movimentacao.getCriadoEm(),
                movimentacao.getDecididoEm()
        );
    }


}