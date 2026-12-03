package com.example.springb.controllers;

import com.example.springb.models.Ciudadano;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.CiudadanoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Ciudadanos con los datos de su cuenta. */
@RestController
@RequestMapping("/api/ciudadanos")
public class CiudadanoController {

    private final CiudadanoService ciudadanoService;

    public CiudadanoController(CiudadanoService ciudadanoService) {
        this.ciudadanoService = ciudadanoService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Ciudadano> listar() {
        return ciudadanoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Ciudadano obtener(@PathVariable Long id) {
        return ciudadanoService.obtener(id);
    }
}
