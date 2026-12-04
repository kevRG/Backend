package com.example.springb.controllers;

import com.example.springb.models.EvidenciaReporte;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.EvidenciaReporteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Fotografías de los reportes (máximo 3 por reporte). Se crean colgadas del reporte:
 * POST /api/reportes/{idReporte}/evidencias. El resto va en /api/evidencias.
 */
@RestController
@RequestMapping("/api")
public class EvidenciaReporteController {

    private final EvidenciaReporteService evidenciaReporteService;

    public EvidenciaReporteController(EvidenciaReporteService evidenciaReporteService) {
        this.evidenciaReporteService = evidenciaReporteService;
    }

    @GetMapping("/evidencias")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<EvidenciaReporte> listar(@RequestParam(required = false) Long idReporte) {
        return idReporte == null ? evidenciaReporteService.obtenerTodas()
                : evidenciaReporteService.obtenerPorReporte(idReporte);
    }

    @GetMapping("/evidencias/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public EvidenciaReporte obtener(@PathVariable Long id) {
        return evidenciaReporteService.obtener(id);
    }

    @PostMapping("/reportes/{idReporte}/evidencias")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    @ResponseStatus(HttpStatus.CREATED)
    public EvidenciaReporte crear(@PathVariable Long idReporte, @RequestBody EvidenciaReporte datos) {
        return evidenciaReporteService.crear(idReporte, datos);
    }

    @PutMapping("/evidencias/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public EvidenciaReporte actualizar(@PathVariable Long id, @RequestBody EvidenciaReporte datos) {
        return evidenciaReporteService.actualizar(id, datos);
    }

    @DeleteMapping("/evidencias/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        evidenciaReporteService.eliminar(id);
    }
}
