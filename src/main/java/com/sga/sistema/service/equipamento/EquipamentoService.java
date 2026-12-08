package com.sga.sistema.service.equipamento;

import com.sga.sistema.dto.equipamento.EquipamentoAtualizacaoDTO;
import com.sga.sistema.dto.equipamento.EquipamentoCadastroDTO;
import com.sga.sistema.dto.equipamento.EquipamentoRespostaDTO;
import com.sga.sistema.model.equipamento.Equipamento;
import com.sga.sistema.model.equipamento.EstadoEquipamento;
import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.repository.EquipamentoRepository;
import com.sga.sistema.repository.UsuarioRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

// Aplica as regras de cadastro, consulta e atualização dos equipamentos

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final UsuarioRepository usuarioRepository;

    public EquipamentoService(
            EquipamentoRepository equipamentoRepository,
            UsuarioRepository usuarioRepository) {
        this.equipamentoRepository = equipamentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public EquipamentoRespostaDTO cadastrar(EquipamentoCadastroDTO dados) {
        String numeroSerie = normalizarOpcional(dados.getNumeroSerie());

        validarNumeroSerieDisponivel(numeroSerie, null);

        Usuario tecnico = buscarTecnico(dados.getTecnicoResponsavelId());

        Usuario colaborador = null;
        if (dados.getUsuarioAtualId() != null) {
            colaborador = buscarColaborador(dados.getUsuarioAtualId());
        }

        Equipamento equipamento = new Equipamento();
        equipamento.setTipo(dados.getTipo().trim());
        equipamento.setModelo(dados.getModelo().trim());
        equipamento.setNumeroSerie(numeroSerie);
        equipamento.setFornecedor(normalizarOpcional(dados.getFornecedor()));
        equipamento.setTecnicoResponsavel(tecnico);

        if (colaborador != null) {
            equipamento.setUsuarioAtual(colaborador);
            equipamento.setEstadoAtual(EstadoEquipamento.EM_USO);
        }

        return converterParaResposta(equipamentoRepository.save(equipamento));
    }

    @Transactional(readOnly = true)
    public Page<EquipamentoRespostaDTO> listar(
            String tipo,
            String modelo,
            String numeroSerie,
            com.sga.sistema.model.equipamento.EstadoEquipamento estado,
            Pageable pageable) {

    return equipamentoRepository.buscarComFiltros(
            normalizarFiltro(tipo),
            normalizarFiltro(modelo),
            normalizarFiltro(numeroSerie),
            estado,
            pageable
    ).map(this::converterParaResposta);
    }

    @Transactional(readOnly = true)
    public EquipamentoRespostaDTO buscarPorId(Long id) {
        return converterParaResposta(buscarEquipamento(id));
    }

    @Transactional
    public EquipamentoRespostaDTO atualizar(
            Long id,
            EquipamentoAtualizacaoDTO dados) {

        Equipamento equipamento = buscarEquipamento(id);
        String numeroSerie = normalizarOpcional(dados.getNumeroSerie());

        validarNumeroSerieDisponivel(numeroSerie, id);

        Usuario tecnico = buscarTecnico(dados.getTecnicoResponsavelId());

        equipamento.setTipo(dados.getTipo().trim());
        equipamento.setModelo(dados.getModelo().trim());
        equipamento.setNumeroSerie(numeroSerie);
        equipamento.setFornecedor(normalizarOpcional(dados.getFornecedor()));
        equipamento.setTecnicoResponsavel(tecnico);

        return converterParaResposta(equipamentoRepository.save(equipamento));
    }

    private Equipamento buscarEquipamento(Long id) {
        return equipamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipamento não encontrado."));
    }

    private Usuario buscarTecnico(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Técnico responsável não encontrado."));

        if (usuario.getPerfil() != PerfilUsuario.TECNICO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O responsável pelo equipamento deve ter perfil TECNICO.");
        }

        return usuario;
    }

    private Usuario buscarColaborador(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Colaborador não encontrado."));

        if (usuario.getPerfil() != PerfilUsuario.COLABORADOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O usuário informado deve ter perfil COLABORADOR.");
        }

        return usuario;
    }

    private void validarNumeroSerieDisponivel(String numeroSerie, Long idAtual) {
        if (numeroSerie == null) {
            return;
        }

        boolean jaExiste = idAtual == null
                ? equipamentoRepository.existsByNumeroSerie(numeroSerie)
                : equipamentoRepository.existsByNumeroSerieAndIdNot(
                        numeroSerie, idAtual);

        if (jaExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um equipamento com esse número de série.");
        }
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }

    private EquipamentoRespostaDTO converterParaResposta(Equipamento equipamento) {
        Usuario tecnico = equipamento.getTecnicoResponsavel();
        Usuario usuarioAtual = equipamento.getUsuarioAtual();

        return new EquipamentoRespostaDTO(
                equipamento.getId(),
                equipamento.getTipo(),
                equipamento.getModelo(),
                equipamento.getNumeroSerie(),
                equipamento.getFornecedor(),
                equipamento.getEstadoAtual(),
                tecnico.getId(),
                tecnico.getNome(),
                usuarioAtual == null ? null : usuarioAtual.getId(),
                usuarioAtual == null ? null : usuarioAtual.getNome(),
                equipamento.getCriadoEm()
        );
    }

    private String normalizarFiltro(String valor) {
    if (valor == null || valor.isBlank()) {
        return "";
    }

    return valor.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public Page<EquipamentoRespostaDTO> listarDoUsuarioAtual(
            Long usuarioAtualId,
            String tipo,
            String modelo,
            String numeroSerie,
            EstadoEquipamento estado,
            Pageable pageable) {

        return equipamentoRepository.buscarDoUsuarioAtualComFiltros(
                usuarioAtualId,
                normalizarFiltro(tipo),
                normalizarFiltro(modelo),
                normalizarFiltro(numeroSerie),
                estado,
                pageable
        ).map(this::converterParaResposta);
    }

    @Transactional(readOnly = true)
    public EquipamentoRespostaDTO buscarPorIdDoUsuarioAtual(
            Long id,
            Long usuarioAtualId) {

        Equipamento equipamento = buscarEquipamento(id);

        if (equipamento.getUsuarioAtual() == null
                || !equipamento.getUsuarioAtual().getId().equals(usuarioAtualId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Equipamento não encontrado.");
        }

        return converterParaResposta(equipamento);
    }

    @Transactional
    public EquipamentoRespostaDTO alocarInicial(Long equipamentoId, Long usuarioId) {
        Equipamento equipamento = buscarEquipamento(equipamentoId);

        if (equipamento.getEstadoAtual() != EstadoEquipamento.EM_ESTOQUE
                || equipamento.getUsuarioAtual() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O equipamento não está disponível para alocação inicial.");
        }

        Usuario colaborador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Colaborador não encontrado."));

        if (colaborador.getPerfil() != PerfilUsuario.COLABORADOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O usuário informado deve ter perfil COLABORADOR.");
        }

        equipamento.setUsuarioAtual(colaborador);
        equipamento.setEstadoAtual(EstadoEquipamento.EM_USO);

        return converterParaResposta(equipamentoRepository.save(equipamento));
    }

    @Transactional
    public EquipamentoRespostaDTO alterarUsuarioAtual(
            Long equipamentoId,
            Long usuarioId) {

        Equipamento equipamento = buscarEquipamento(equipamentoId);
        Usuario colaborador = buscarColaborador(usuarioId);

        equipamento.setUsuarioAtual(colaborador);
        equipamento.setEstadoAtual(EstadoEquipamento.EM_USO);

        return converterParaResposta(equipamentoRepository.save(equipamento));
    }

    @Transactional
    public void excluir(Long id) {
        Equipamento equipamento = buscarEquipamento(id);

        if (equipamento.getEstadoAtual() != EstadoEquipamento.EM_ESTOQUE
                || equipamento.getUsuarioAtual() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Só é possível excluir equipamentos sem usuário atual e em estoque.");
        }

        equipamentoRepository.delete(equipamento);
    }

    @Transactional
    public EquipamentoRespostaDTO liberar(Long equipamentoId) {
        Equipamento equipamento = buscarEquipamento(equipamentoId);

        equipamento.setUsuarioAtual(null);
        equipamento.setEstadoAtual(EstadoEquipamento.EM_ESTOQUE);

        return converterParaResposta(equipamentoRepository.save(equipamento));
    }

}