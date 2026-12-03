package com.example.springb.controllers;

import com.example.springb.models.Tuberia;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.TuberiaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Tuberías; con ?idRed= solo las de esa red. */
@RestController
@RequestMapping("/api/tuberias")
public class TuberiaController {

    private final TuberiaService tuberiaService;

    public TuberiaController(TuberiaService tuberiaService) {
        this.tuberiaService = tuberiaService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Tuberia> listar(@RequestParam(required = false) Long idRed) {
        if (idRed != null) {
            return tuberiaService.obtenerPorRed(idRed);
        }
        return tuberiaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Tuberia obtener(@PathVariable Long id) {
        return tuberiaService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Tuberia crear(@RequestBody Tuberia datos) {
        return tuberiaService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Tuberia actualizar(@PathVariable Long id, @RequestBody Tuberia datos) {
        return tuberiaService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        tuberiaService.eliminar(id);
    }
}
