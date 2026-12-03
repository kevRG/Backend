package com.example.springb.controllers;

import com.example.springb.models.Asignacion;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.AsignacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Técnicos asignados a los reportes; con ?idReporte= o ?idTecnico= se filtran. */
@RestController
@RequestMapping("/api")
public class AsignacionController {

    private final AsignacionService asignacionService;

    public AsignacionController(AsignacionService asignacionService) {
        this.asignacionService = asignacionService;
    }

    @GetMapping("/asignaciones")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Asignacion> listar(@RequestParam(required = false) Long idReporte, @RequestParam(required = false) Long idTecnico) {
        if (idReporte != null) {
            return asignacionService.obtenerPorReporte(idReporte);
        }
        if (idTecnico != null) {
            return asignacionService.obtenerPorTecnico(idTecnico);
        }
        return asignacionService.obtenerTodas();
    }

    @GetMapping("/asignaciones/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Asignacion obtener(@PathVariable Long id) {
        return asignacionService.obtener(id);
    }

    /** Asigna un técnico al reporte {id}. */
    @PostMapping("/reportes/{id}/asignaciones")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Asignacion crear(@PathVariable Long id, @RequestBody Asignacion datos) {
        return asignacionService.crear(id, datos.getIdTecnico(), datos.getObservaciones());
    }
}
