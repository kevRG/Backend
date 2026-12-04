package com.example.springb.controllers;

import com.example.springb.models.CodigoPostal;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.CodigoPostalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Códigos postales; con ?idMunicipio= solo los de ese municipio. */
@RestController
@RequestMapping("/api/codigos-postales")
public class CodigoPostalController {

    private final CodigoPostalService codigoPostalService;

    public CodigoPostalController(CodigoPostalService codigoPostalService) {
        this.codigoPostalService = codigoPostalService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<CodigoPostal> listar(@RequestParam(required = false) Long idMunicipio) {
        if (idMunicipio != null) {
            return codigoPostalService.obtenerPorMunicipio(idMunicipio);
        }
        return codigoPostalService.obtenerTodos();
    }

    @GetMapping("/{codigo}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public CodigoPostal obtener(@PathVariable String codigo) {
        return codigoPostalService.obtener(codigo);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public CodigoPostal crear(@RequestBody CodigoPostal datos) {
        return codigoPostalService.crear(datos);
    }

    @PutMapping("/{codigo}")
    @RequiereRol(Roles.ADMIN)
    public CodigoPostal actualizar(@PathVariable String codigo, @RequestBody CodigoPostal datos) {
        return codigoPostalService.actualizar(codigo, datos.getIdMunicipio());
    }

    @DeleteMapping("/{codigo}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String codigo) {
        codigoPostalService.eliminar(codigo);
    }
}
