
package com.sga.sistema.controller;

import com.sga.sistema.dto.usuario.UsuarioCadastroDTO;
import com.sga.sistema.dto.usuario.UsuarioAtualizacaoDTO;
import com.sga.sistema.dto.usuario.UsuarioRespostaDTO;
import com.sga.sistema.model.usuario.PerfilUsuario;
import com.sga.sistema.model.usuario.Usuario;
import com.sga.sistema.service.usuario.UsuarioService;
import com.sga.sistema.dto.usuario.AlteracaoSenhaDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;

// Controlador responsável por gerenciar as requisições de cadastro, listagem, busca, atualização e exclusão de usuários.

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PreAuthorize("hasRole('TECNICO')")
    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> cadastrar(
            @Valid @RequestBody UsuarioCadastroDTO dados) {

        Usuario usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaResposta(usuario));
    }

    @PreAuthorize("hasRole('TECNICO')")
    @GetMapping
    public Page<UsuarioRespostaDTO> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) PerfilUsuario perfil,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return usuarioService.listarTodos(nome, email, perfil, pageable)
                .map(this::converterParaResposta);
    }

    @PreAuthorize("hasRole('TECNICO') or authentication.name == #id.toString()")
    @GetMapping("/{id}")
    public UsuarioRespostaDTO buscarPorId(@P("id") @PathVariable Long id) {
        return converterParaResposta(usuarioService.buscarPorId(id));
    }

    @PreAuthorize("hasRole('TECNICO')")
    @GetMapping("/email")
    public UsuarioRespostaDTO buscarPorEmail(@RequestParam String email) {
        return converterParaResposta(usuarioService.buscarPorEmail(email));
    }

    @PreAuthorize("hasRole('TECNICO') or authentication.name == #id.toString()")
    @PutMapping("/{id}")
    public UsuarioRespostaDTO atualizar(
            @P("id") @PathVariable Long id,
            @Valid @RequestBody UsuarioAtualizacaoDTO dados) {

        return converterParaResposta(usuarioService.atualizar(id, dados));
    }

    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarMinhaSenha(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AlteracaoSenhaDTO dados) {

        Long idUsuarioAutenticado = Long.valueOf(jwt.getSubject());

        usuarioService.alterarSenha(
                idUsuarioAutenticado,
                dados.getSenhaAtual(),
                dados.getNovaSenha());

        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('TECNICO') and authentication.name != #id.toString()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@P("id")  @PathVariable Long id) {

        usuarioService.excluir(id);

        return ResponseEntity.noContent().build();
    }

    private UsuarioRespostaDTO converterParaResposta(Usuario usuario) {
        return new UsuarioRespostaDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.getCriadoEm());
    }
}
