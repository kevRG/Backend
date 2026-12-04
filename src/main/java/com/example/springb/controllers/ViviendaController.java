package com.example.springb.controllers;

import com.example.springb.models.Vivienda;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.ViviendaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Viviendas; con ?idCiudadano= solo las de ese ciudadano. */
@RestController
@RequestMapping("/api/viviendas")
public class ViviendaController {

    private final ViviendaService viviendaService;

    public ViviendaController(ViviendaService viviendaService) {
        this.viviendaService = viviendaService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Vivienda> listar(@RequestParam(required = false) Long idCiudadano) {
        if (idCiudadano != null) {
            return viviendaService.obtenerPorCiudadano(idCiudadano);
        }
        return viviendaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Vivienda obtener(@PathVariable Long id) {
        return viviendaService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Vivienda crear(@RequestBody Vivienda datos) {
        return viviendaService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Vivienda actualizar(@PathVariable Long id, @RequestBody Vivienda datos) {
        return viviendaService.actualizar(id, datos);
    }
}
