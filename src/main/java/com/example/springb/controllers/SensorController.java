package com.example.springb.controllers;

import com.example.springb.models.Sensor;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.SensorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Sensores; con ?idDeposito= solo los de ese depósito. */
@RestController
@RequestMapping("/api/sensores")
public class SensorController {

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Sensor> listar(@RequestParam(required = false) Long idDeposito) {
        if (idDeposito != null) {
            return sensorService.obtenerPorDeposito(idDeposito);
        }
        return sensorService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Sensor obtener(@PathVariable Long id) {
        return sensorService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Sensor crear(@RequestBody Sensor datos) {
        return sensorService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Sensor actualizar(@PathVariable Long id, @RequestBody Sensor datos) {
        return sensorService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        sensorService.eliminar(id);
    }
}
