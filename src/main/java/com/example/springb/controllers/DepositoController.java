package com.example.springb.controllers;

import com.example.springb.dto.CreateDepositoDTO;
import com.example.springb.models.Deposito;
import com.example.springb.services.DepositoService;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depositos")
public class DepositoController {

    private final DepositoService depositoService;

    public DepositoController(DepositoService depositoService) {
        this.depositoService = depositoService;
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public ResponseEntity<List<Deposito>> listarDepositos() {
        return ResponseEntity.ok(depositoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public ResponseEntity<Deposito> obtenerDeposito(@PathVariable Long id) {
        return ResponseEntity.ok(depositoService.obtener(id));
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Deposito> crearDeposito(@RequestBody CreateDepositoDTO dto) {
        Deposito creado = depositoService.crear(dto, dto.getIdRed(), dto.getIdColonia());
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Deposito> actualizarDeposito(@PathVariable Long id, @RequestBody CreateDepositoDTO dto) {
        /* Si no se mandan la red ni la colonia, se conservan las actuales. */
        if (dto.getIdRed() == null && dto.getIdColonia() == null) {
            return ResponseEntity.ok(depositoService.actualizar(id, dto));
        }
        return ResponseEntity.ok(depositoService.actualizar(id, dto, dto.getIdRed(), dto.getIdColonia()));
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public ResponseEntity<Void> eliminarDeposito(@PathVariable Long id) {
        depositoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
