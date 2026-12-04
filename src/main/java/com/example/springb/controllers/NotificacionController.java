package com.example.springb.controllers;

import com.example.springb.models.Notificacion;
import com.example.springb.security.RequiereRol;
import com.example.springb.security.Roles;
import com.example.springb.services.NotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Alertas de la campana del panel. ?leida=false regresa solo las pendientes. */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    /** Cuerpo de PATCH /{id}/leida: { "leida": true }. */
    public record CambioLeida(Boolean leida) {
    }

    @GetMapping
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public List<Notificacion> listar(@RequestParam(required = false) Boolean leida) {
        return leida == null ? notificacionService.obtenerTodas() : notificacionService.obtenerPorLeida(leida);
    }

    @GetMapping("/{id}")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Notificacion obtener(@PathVariable Long id) {
        return notificacionService.obtener(id);
    }

    @PostMapping
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Notificacion crear(@RequestBody Notificacion datos) {
        return notificacionService.crear(datos);
    }

    @PutMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    public Notificacion actualizar(@PathVariable Long id, @RequestBody Notificacion datos) {
        return notificacionService.actualizar(id, datos);
    }

    @PatchMapping("/{id}/leida")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Notificacion marcarLeida(@PathVariable Long id, @RequestBody CambioLeida cambio) {
        if (cambio == null || cambio.leida() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "leida es obligatorio (true o false)");
        }
        return notificacionService.marcarLeida(id, cambio.leida());
    }

    /** Marca todas las pendientes como leídas. Responde { "actualizadas": n }. */
    @PatchMapping("/leidas")
    @RequiereRol({Roles.ADMIN, Roles.TECNICO})
    public Map<String, Integer> marcarTodasLeidas() {
        return Map.of("actualizadas", notificacionService.marcarTodasLeidas());
    }

    @DeleteMapping("/{id}")
    @RequiereRol(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        notificacionService.eliminar(id);
    }
}
