package com.example.springb.controllers;

import com.example.springb.models.ResumenPublico;
import com.example.springb.models.SuministroColonia;
import com.example.springb.services.ResumenPublicoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Datos de la portada (index.html), que se ve sin iniciar sesión. /api/publico/** está excluido
 * del AuthInterceptor en WebConfig, por eso no lleva @RequiereRol. Solo regresa totales.
 */
@RestController
@RequestMapping("/api/publico")
public class ResumenPublicoController {

    private final ResumenPublicoService resumenPublicoService;

    public ResumenPublicoController(ResumenPublicoService resumenPublicoService) {
        this.resumenPublicoService = resumenPublicoService;
    }

    @GetMapping("/resumen")
    public ResumenPublico obtenerResumen() {
        return resumenPublicoService.obtenerResumen();
    }

    @GetMapping("/colonias")
    public List<SuministroColonia> obtenerSuministroColonias() {
        return resumenPublicoService.obtenerSuministroColonias();
    }
}
