package com.sga.sistema.service.movimentacao;

import com.sga.sistema.dto.movimentacao.MovimentacaoRespostaDTO;
import com.sga.sistema.dto.movimentacao.SolicitacaoMovimentacaoDTO;
import com.sga.sistema.model.equipamento.Equipamento;
import com.sga.sistema.model.equipamento.EstadoEquipamento;
import com.sga.sistema.model.movimentacao.EstadoMovimentacao;
import com.sga.sistema.model.movimentacao.Movimentacao;
import com.sga.sistema.model.movimentacao.TipoMovimentacao;
import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.repository.EquipamentoRepository;
import com.sga.sistema.repository.MovimentacaoRepository;
import com.sga.sistema.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

// Valida e registra solicitações de movimentação de equipamentos

@Service
public class MovimentacaoService {

        private final MovimentacaoRepository movimentacaoRepository;
        private final EquipamentoRepository equipamentoRepository;
        private final UsuarioRepository usuarioRepository;

        public MovimentacaoService(
            MovimentacaoRepository movimentacaoRepository,
            EquipamentoRepository equipamentoRepository,
            UsuarioRepository usuarioRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.usuarioRepository = usuarioRepository;
        }

        @Transactional
        public MovimentacaoRespostaDTO solicitar(
            Long solicitanteId,
            SolicitacaoMovimentacaoDTO dados) {

        Usuario solicitante = usuarioRepository.findById(solicitanteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário solicitante não encontrado."));

        if (solicitante.getPerfil() != PerfilUsuario.COLABORADOR) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Somente colaboradores podem solicitar movimentações.");
        }

        Equipamento equipamento = equipamentoRepository.findById(dados.getEquipamentoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Equipamento não encontrado."));

        validarEquipamentoParaSolicitacao(equipamento, solicitante, dados);

        Usuario destino = buscarDestino(dados, solicitante);

        boolean existePendente =
                movimentacaoRepository
                        .existsByEquipamento_IdAndSolicitante_IdAndTipoAndStatusAprovacao(
                                equipamento.getId(),
                                solicitante.getId(),
                                dados.getTipo(),
                                EstadoMovimentacao.PENDENTE);

        if (existePendente) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você já possui uma solicitação igual pendente para este equipamento.");
        }

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setEquipamento(equipamento);
        movimentacao.setSolicitante(solicitante);
        movimentacao.setUsuarioDestino(destino);
        movimentacao.setTipo(dados.getTipo());
        movimentacao.setStatusAprovacao(EstadoMovimentacao.PENDENTE);
        movimentacao.setJustificativa(dados.getJustificativa());

        return converterParaResposta(movimentacaoRepository.save(movimentacao));
         }

        private void validarEquipamentoParaSolicitacao(
            Equipamento equipamento,
            Usuario solicitante,
            SolicitacaoMovimentacaoDTO dados) {

        TipoMovimentacao tipo = dados.getTipo();

        if (tipo == TipoMovimentacao.RESERVA
                || tipo == TipoMovimentacao.EMPRESTIMO) {

            if (equipamento.getEstadoAtual() != EstadoEquipamento.EM_ESTOQUE
                    || equipamento.getUsuarioAtual() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Reserva e empréstimo só podem ser solicitados para equipamentos em estoque.");
            }
            return;
        }

        if (tipo == TipoMovimentacao.DEVOLUCAO
                || tipo == TipoMovimentacao.TRANSFERENCIA) {

            if (equipamento.getUsuarioAtual() == null
                    || !equipamento.getUsuarioAtual().getId().equals(solicitante.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Você só pode solicitar movimentações de equipamentos atribuídos a você.");
            }
        }
        }

        private Usuario buscarDestino(
            SolicitacaoMovimentacaoDTO dados,
            Usuario solicitante) {

        if (dados.getTipo() != TipoMovimentacao.TRANSFERENCIA) {
            if (dados.getUsuarioDestinoId() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Informe usuário de destino somente para uma transferência.");
            }
            return null;
        }

        if (dados.getUsuarioDestinoId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o usuário de destino da transferência.");
        }

        if (dados.getUsuarioDestinoId().equals(solicitante.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O usuário de destino deve ser diferente do solicitante.");
        }

        Usuario destino = usuarioRepository.findById(dados.getUsuarioDestinoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário de destino não encontrado."));

        if (destino.getPerfil() != PerfilUsuario.COLABORADOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O destino da transferência deve ser um colaborador.");
        }

        return destino;
        }

        private MovimentacaoRespostaDTO converterParaResposta(
            Movimentacao movimentacao) {

        return new MovimentacaoRespostaDTO(
                movimentacao.getId(),
                movimentacao.getEquipamento().getId(),
                movimentacao.getSolicitante().getId(),
                movimentacao.getUsuarioDestino() == null
                        ? null
                        : movimentacao.getUsuarioDestino().getId(),
                movimentacao.getTecnicoAprovador() == null
                        ? null
                        : movimentacao.getTecnicoAprovador().getId(),
                movimentacao.getTipo(),
                movimentacao.getStatusAprovacao(),
                movimentacao.getJustificativa(),
                movimentacao.getMotivoReprovacao(),
                movimentacao.getCriadoEm(),
                movimentacao.getDecididoEm());
        }

        @Transactional
        public MovimentacaoRespostaDTO aprovar(Long tecnicoId, Long movimentacaoId) {
        Usuario tecnico = buscarTecnico(tecnicoId);
        Movimentacao movimentacao = buscarPendente(movimentacaoId);

        aplicarMovimentacao(movimentacao);

        movimentacao.setStatusAprovacao(EstadoMovimentacao.APROVADO);
        movimentacao.setTecnicoAprovador(tecnico);
        movimentacao.setDecididoEm(LocalDateTime.now());

        return converterParaResposta(movimentacaoRepository.save(movimentacao));
        }

        @Transactional
        public MovimentacaoRespostaDTO reprovar(
                Long tecnicoId,
                Long movimentacaoId,
                String motivo) {

        Usuario tecnico = buscarTecnico(tecnicoId);
        Movimentacao movimentacao = buscarPendente(movimentacaoId);

        movimentacao.setStatusAprovacao(EstadoMovimentacao.REPROVADO);
        movimentacao.setTecnicoAprovador(tecnico);
        movimentacao.setMotivoReprovacao(motivo.trim());
        movimentacao.setDecididoEm(LocalDateTime.now());

        return converterParaResposta(movimentacaoRepository.save(movimentacao));
        }

        private Usuario buscarTecnico(Long tecnicoId) {
        Usuario tecnico = usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Técnico não encontrado."));

        if (tecnico.getPerfil() != PerfilUsuario.TECNICO) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Somente um técnico pode decidir movimentações.");
        }

        return tecnico;
        }

        private Movimentacao buscarPendente(Long movimentacaoId) {
        Movimentacao movimentacao = movimentacaoRepository.findById(movimentacaoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Movimentação não encontrada."));

        if (movimentacao.getStatusAprovacao() != EstadoMovimentacao.PENDENTE) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A movimentação já foi decidida.");
        }

        return movimentacao;
        }

        private void aplicarMovimentacao(Movimentacao movimentacao) {
        Equipamento equipamento = movimentacao.getEquipamento();

        switch (movimentacao.getTipo()) {
                case RESERVA:
                validarDisponivel(equipamento);
                equipamento.setEstadoAtual(EstadoEquipamento.RESERVADO);
                break;

                case EMPRESTIMO:
                validarDisponivel(equipamento);
                equipamento.setUsuarioAtual(movimentacao.getSolicitante());
                equipamento.setEstadoAtual(EstadoEquipamento.EM_USO);
                break;

                case DEVOLUCAO:
                validarAtribuidoAoSolicitante(equipamento, movimentacao);
                equipamento.setUsuarioAtual(null);
                equipamento.setEstadoAtual(EstadoEquipamento.EM_ESTOQUE);
                break;

                case TRANSFERENCIA:
                validarAtribuidoAoSolicitante(equipamento, movimentacao);
                equipamento.setUsuarioAtual(movimentacao.getUsuarioDestino());
                equipamento.setEstadoAtual(EstadoEquipamento.EM_USO);
                break;
        }

        equipamentoRepository.save(equipamento);
        }

        private void validarDisponivel(Equipamento equipamento) {
        if (equipamento.getEstadoAtual() != EstadoEquipamento.EM_ESTOQUE
                || equipamento.getUsuarioAtual() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "O equipamento não está mais disponível.");
        }
        }

        private void validarAtribuidoAoSolicitante(
                Equipamento equipamento,
                Movimentacao movimentacao) {

        if (equipamento.getUsuarioAtual() == null
                || !equipamento.getUsuarioAtual().getId()
                        .equals(movimentacao.getSolicitante().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "O equipamento não está mais atribuído ao solicitante.");
        }
        }

        @Transactional(readOnly = true)
        public Page<MovimentacaoRespostaDTO> listarMinhas(
                Long solicitanteId,
                Pageable pageable) {

        return movimentacaoRepository
                .findBySolicitante_Id(solicitanteId, pageable)
                .map(this::converterParaResposta);
        }

        @Transactional(readOnly = true)
        public Page<MovimentacaoRespostaDTO> listarTodas(
                EstadoMovimentacao status,
                Pageable pageable) {

        Page<Movimentacao> movimentacoes = status == null
                ? movimentacaoRepository.findAll(pageable)
                : movimentacaoRepository.findByStatusAprovacao(status, pageable);

        return movimentacoes.map(this::converterParaResposta);
        }

}