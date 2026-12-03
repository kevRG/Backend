package com.example.springb.controllers;

import com.example.springb.dto.UsuarioToken;
import com.example.springb.models.Abastecimiento;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.AbastecimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Abastecimientos. El responsable es el usuario del token. */
@RestController
@RequestMapping("/api/abastecimientos")
public class AbastecimientoController {

    private final AbastecimientoService abastecimientoService;

    public AbastecimientoController(AbastecimientoService abastecimientoService) {
        this.abastecimientoService = abastecimientoService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Abastecimiento> listar(@RequestParam(required = false) Long idDeposito, @RequestParam(required = false) Long idFuente) {
        if (idDeposito != null) {
            return abastecimientoService.obtenerPorDeposito(idDeposito);
        }
        if (idFuente != null) {
            return abastecimientoService.obtenerPorFuente(idFuente);
        }
        return abastecimientoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Abastecimiento obtener(@PathVariable Long id) {
        return abastecimientoService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Abastecimiento crear(@RequestBody Abastecimiento datos, @RequestAttribute("usuario") UsuarioToken usuario) {
        return abastecimientoService.crear(datos, (long) usuario.id());
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Abastecimiento actualizar(@PathVariable Long id, @RequestBody Abastecimiento datos) {
        return abastecimientoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        abastecimientoService.eliminar(id);
    }
}
