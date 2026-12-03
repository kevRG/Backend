package com.example.springb.controllers;

import com.example.springb.models.RedColonia;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.RedColoniaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Colonias que abastece cada red. La llave es idRed + idColonia. */
@RestController
@RequestMapping("/api/redes-colonias")
public class RedColoniaController {

    private final RedColoniaService redColoniaService;

    public RedColoniaController(RedColoniaService redColoniaService) {
        this.redColoniaService = redColoniaService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<RedColonia> listar(@RequestParam(required = false) Long idRed, @RequestParam(required = false) Long idColonia) {
        if (idRed != null) {
            return redColoniaService.obtenerPorRed(idRed);
        }
        if (idColonia != null) {
            return redColoniaService.obtenerPorColonia(idColonia);
        }
        return redColoniaService.obtenerTodas();
    }

    @GetMapping("/{idRed}/{idColonia}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public RedColonia obtener(@PathVariable Long idRed, @PathVariable Long idColonia) {
        return redColoniaService.obtener(idRed, idColonia);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public RedColonia crear(@RequestBody RedColonia datos) {
        return redColoniaService.crear(datos);
    }

    /** Solo cambia fechaInicioServicio. */
    @PutMapping("/{idRed}/{idColonia}")
    @RequiereRol(Roles.ADMIN)
    public RedColonia actualizar(@PathVariable Long idRed, @PathVariable Long idColonia, @RequestBody RedColonia datos) {
        return redColoniaService.actualizar(idRed, idColonia, datos.getFechaInicioServicio());
    }

    @DeleteMapping("/{idRed}/{idColonia}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long idRed, @PathVariable Long idColonia) {
        redColoniaService.eliminar(idRed, idColonia);
    }
}
