package com.example.springb.dto;

/** Cuerpo de PATCH /api/reportes/{id}/estado. El campo que no se mande conserva su valor. */
public record CambiarEstadoReporteRequest(
        String estado,
        String nivelPrioridad) {
}
