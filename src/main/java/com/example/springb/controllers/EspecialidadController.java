package com.example.springb.controllers;

import com.example.springb.models.Especialidad;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.EspecialidadService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Especialidades de los técnicos. */
@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    public EspecialidadController(EspecialidadService especialidadService) {
        this.especialidadService = especialidadService;
    }

    @GetMapping
    @RequiereRol(Roles.ADMIN)
    public List<Especialidad> listar() {
        return especialidadService.obtenerTodas();
    }
}
