package com.example.springb.controllers;

import com.example.springb.models.LecturaSensor;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.LecturaSensorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Lecturas de los sensores. El técnico también puede registrarlas. */
@RestController
@RequestMapping("/api/lecturas")
public class LecturaSensorController {

    private final LecturaSensorService lecturaSensorService;

    public LecturaSensorController(LecturaSensorService lecturaSensorService) {
        this.lecturaSensorService = lecturaSensorService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<LecturaSensor> listar(@RequestParam(required = false) Long idSensor, @RequestParam(required = false) Long idDeposito) {
        if (idSensor != null) {
            return lecturaSensorService.obtenerPorSensor(idSensor);
        }
        if (idDeposito != null) {
            return lecturaSensorService.obtenerPorDeposito(idDeposito);
        }
        return lecturaSensorService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public LecturaSensor obtener(@PathVariable Long id) {
        return lecturaSensorService.obtener(id);
    }

    @PostMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    @ResponseStatus(HttpStatus.CREATED)
    public LecturaSensor crear(@RequestBody LecturaSensor datos) {
        return lecturaSensorService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public LecturaSensor actualizar(@PathVariable Long id, @RequestBody LecturaSensor datos) {
        return lecturaSensorService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        lecturaSensorService.eliminar(id);
    }
}
