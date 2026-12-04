package com.example.springb.dto;

/** Cuerpo de PATCH /api/usuarios/{id}/estado: "activo" o "inactivo". */
public record CambiarEstadoUsuarioRequest(String estado) {
}
