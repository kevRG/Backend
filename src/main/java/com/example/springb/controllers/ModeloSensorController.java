package com.example.springb.controllers;

import com.example.springb.models.ModeloSensor;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.ModeloSensorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Modelos de sensor. */
@RestController
@RequestMapping("/api/modelos-sensor")
public class ModeloSensorController {

    private final ModeloSensorService modeloSensorService;

    public ModeloSensorController(ModeloSensorService modeloSensorService) {
        this.modeloSensorService = modeloSensorService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<ModeloSensor> listar() {
        return modeloSensorService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public ModeloSensor obtener(@PathVariable Long id) {
        return modeloSensorService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public ModeloSensor crear(@RequestBody ModeloSensor datos) {
        return modeloSensorService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ModeloSensor actualizar(@PathVariable Long id, @RequestBody ModeloSensor datos) {
        return modeloSensorService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        modeloSensorService.eliminar(id);
    }
}
