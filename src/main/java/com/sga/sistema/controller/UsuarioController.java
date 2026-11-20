
package com.sga.sistema.controller;

import com.sga.sistema.dto.usuario.UsuarioCadastroDTO;
import com.sga.sistema.dto.usuario.UsuarioAtualizacaoDTO;
import com.sga.sistema.model.PerfilUsuario;
import com.sga.sistema.model.Usuario;
import com.sga.sistema.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controlador responsável por gerenciar as requisições de cadastro, listagem, busca, atualização e exclusão de usuários.

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<Usuario> cadastrar(
            @Valid @RequestBody UsuarioCadastroDTO dados) {

        Usuario usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @GetMapping
    public Page<Usuario> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) PerfilUsuario perfil,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return usuarioService.listarTodos(
                nome,
                email,
                perfil,
                pageable
        );
    }

    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {

        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/email")
    public Usuario buscarPorEmail(@RequestParam String email) {

        return usuarioService.buscarPorEmail(email);
    }

    @PutMapping("/{id}")
    public Usuario atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioAtualizacaoDTO dados) {

        return usuarioService.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        usuarioService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
