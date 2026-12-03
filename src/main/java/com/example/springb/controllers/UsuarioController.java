package com.example.springb.controllers;

import com.example.springb.dto.CambiarEstadoUsuarioRequest;
import com.example.springb.dto.CreateUsuarioDTO;
import com.example.springb.models.Usuario;
import com.example.springb.services.UsuarioService;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Usuario> crear(@RequestBody CreateUsuarioDTO dto) {
        Usuario creado = usuarioService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id, @RequestBody CreateUsuarioDTO dto) {
        return ResponseEntity.ok(usuarioService.actualizar(id, dto));
    }

    /** Activa o desactiva la cuenta. */
    @PatchMapping("/{id}/estado")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Usuario> cambiarEstado(@PathVariable Long id, @RequestBody CambiarEstadoUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
