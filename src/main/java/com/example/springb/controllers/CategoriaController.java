package com.example.springb.controllers;

import com.example.springb.models.CategoriaProblema;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.CategoriaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Categorías de los reportes. */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<CategoriaProblema> listar() {
        return categoriaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public CategoriaProblema obtener(@PathVariable Long id) {
        return categoriaService.obtener(id);
    }
}
