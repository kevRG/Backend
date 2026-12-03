package com.example.springb.controllers;

import com.example.springb.dto.CreateColoniaRequest;
import com.example.springb.models.Colonia;
import com.example.springb.services.ColoniaService;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/colonias")
public class ColoniaController {

    private final ColoniaService coloniaService;

    public ColoniaController(ColoniaService coloniaService) {
        this.coloniaService = coloniaService;
    }

    @GetMapping
    public ResponseEntity<List<Colonia>> listarColonias() {
        return ResponseEntity.ok(coloniaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Colonia> obtenerColonia(@PathVariable Long id) {
        return coloniaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Colonia> crearColonia(@RequestBody CreateColoniaRequest request) {
        Colonia creada = coloniaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Colonia> actualizarColonia(@PathVariable Long id, @RequestBody CreateColoniaRequest request) {
        return ResponseEntity.ok(coloniaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Void> eliminarColonia(@PathVariable Long id) {
        coloniaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
