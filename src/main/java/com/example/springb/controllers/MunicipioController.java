package com.example.springb.controllers;

import com.example.springb.models.Municipio;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.MunicipioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Municipios. */
@RestController
@RequestMapping("/api/municipios")
public class MunicipioController {

    private final MunicipioService municipioService;

    public MunicipioController(MunicipioService municipioService) {
        this.municipioService = municipioService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Municipio> listar() {
        return municipioService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Municipio obtener(@PathVariable Long id) {
        return municipioService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Municipio crear(@RequestBody Municipio datos) {
        return municipioService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Municipio actualizar(@PathVariable Long id, @RequestBody Municipio datos) {
        return municipioService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        municipioService.eliminar(id);
    }
}
