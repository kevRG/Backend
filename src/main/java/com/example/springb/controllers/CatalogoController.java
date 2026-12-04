package com.example.springb.controllers;

import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.CatalogoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Listas fijas que usan los selects del front (tipos de depósito, estados, prioridades...). */
@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Map<String, List<String>> obtenerTodos() {
        return catalogoService.obtenerTodos();
    }
}
