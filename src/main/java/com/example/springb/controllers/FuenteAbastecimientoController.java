package com.example.springb.controllers;

import com.example.springb.models.FuenteAbastecimiento;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.FuenteAbastecimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Fuentes de abastecimiento. */
@RestController
@RequestMapping("/api/fuentes")
public class FuenteAbastecimientoController {

    private final FuenteAbastecimientoService fuenteAbastecimientoService;

    public FuenteAbastecimientoController(FuenteAbastecimientoService fuenteAbastecimientoService) {
        this.fuenteAbastecimientoService = fuenteAbastecimientoService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<FuenteAbastecimiento> listar() {
        return fuenteAbastecimientoService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public FuenteAbastecimiento obtener(@PathVariable Long id) {
        return fuenteAbastecimientoService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public FuenteAbastecimiento crear(@RequestBody FuenteAbastecimiento datos) {
        return fuenteAbastecimientoService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public FuenteAbastecimiento actualizar(@PathVariable Long id, @RequestBody FuenteAbastecimiento datos) {
        return fuenteAbastecimientoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        fuenteAbastecimientoService.eliminar(id);
    }
}
