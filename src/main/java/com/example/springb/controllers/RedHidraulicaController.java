package com.example.springb.controllers;

import com.example.springb.models.RedHidraulica;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.RedHidraulicaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Redes hidráulicas. */
@RestController
@RequestMapping("/api/redes")
public class RedHidraulicaController {

    private final RedHidraulicaService redHidraulicaService;

    public RedHidraulicaController(RedHidraulicaService redHidraulicaService) {
        this.redHidraulicaService = redHidraulicaService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<RedHidraulica> listar() {
        return redHidraulicaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public RedHidraulica obtener(@PathVariable Long id) {
        return redHidraulicaService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public RedHidraulica crear(@RequestBody RedHidraulica datos) {
        return redHidraulicaService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public RedHidraulica actualizar(@PathVariable Long id, @RequestBody RedHidraulica datos) {
        return redHidraulicaService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        redHidraulicaService.eliminar(id);
    }
}
