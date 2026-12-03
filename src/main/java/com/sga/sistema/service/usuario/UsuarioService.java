package com.sga.sistema.service.usuario;

import com.sga.sistema.model.equipamento.Equipamento;
import com.sga.sistema.model.equipamento.EstadoEquipamento;
import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.repository.UsuarioRepository;
import com.sga.sistema.dto.usuario.UsuarioAtualizacaoDTO;
import com.sga.sistema.dto.usuario.UsuarioCadastroDTO;
import com.sga.sistema.repository.EquipamentoRepository;
import com.sga.sistema.repository.RecuperacaoSenhaRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Executa as ações de usuário

@Service
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecuperacaoSenhaRepository recuperacaoSenhaRepository;
    private final EquipamentoRepository equipamentoRepository;

        public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            RecuperacaoSenhaRepository recuperacaoSenhaRepository,
            EquipamentoRepository equipamentoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.recuperacaoSenhaRepository = recuperacaoSenhaRepository;
        this.equipamentoRepository = equipamentoRepository;
    }

    public Usuario cadastrar(UsuarioCadastroDTO dados) {

        if (usuarioRepository.existsByEmail(dados.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        if (dados.getPerfil() == null) {
            throw new ResponseStatusException( HttpStatus.BAD_REQUEST, "O perfil do usuário é obrigatório.");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(dados.getNome());
        usuario.setEmail(dados.getEmail());        
        usuario.setSenha(passwordEncoder.encode(dados.getSenha()));
        usuario.setPerfil(dados.getPerfil());

        return usuarioRepository.save(usuario);
    }


    public Page<Usuario> listarTodos(
            String nome,
            String email,
            PerfilUsuario perfil,
            Pageable pageable) {

        return usuarioRepository.buscarComFiltros(
                nome,
                email,
                perfil,
                pageable
        );
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));
    }

    public Usuario atualizar(Long id, UsuarioAtualizacaoDTO dados) {

        Usuario usuario = buscarPorId(id);

        if (usuarioRepository.existsByEmailAndIdNot(
                dados.getEmail(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "E-mail já cadastrado"
            );
        }

        usuario.setNome(dados.getNome());
        usuario.setEmail(dados.getEmail());

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void alterarSenha(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscarPorId(id);

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha atual está incorreta");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarPorId(id);

        if (equipamentoRepository.existsByTecnicoResponsavel_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reatribua os equipamentos sob responsabilidade deste técnico antes de excluí-lo.");
        }

        List<Equipamento> equipamentos =
                equipamentoRepository.findAllByUsuarioAtual_Id(id);

        for (Equipamento equipamento : equipamentos) {
            equipamento.setUsuarioAtual(null);
            equipamento.setEstadoAtual(EstadoEquipamento.EM_ESTOQUE);
        }

        equipamentoRepository.saveAll(equipamentos);

        recuperacaoSenhaRepository.deleteByUsuario_Id(id);
        usuarioRepository.delete(usuario);
    }
}
