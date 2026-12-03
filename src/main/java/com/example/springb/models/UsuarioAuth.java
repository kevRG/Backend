package com.example.springb.models;

public record UsuarioAuth(
        int id,
        String nombre,
        String correo,
        String contrasenaHash,
        String estado,
        String rol) {
}
