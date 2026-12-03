package com.example.springb.dto;

import com.example.springb.models.UsuarioAuth;

import java.util.List;

public record UsuarioResponse(int id, String name, String email, String role, List<String> roles) {

    public static UsuarioResponse de(UsuarioAuth usuario) {
        return new UsuarioResponse(
                usuario.id(),
                usuario.nombre(),
                usuario.correo(),
                usuario.rol(),
                List.of(usuario.rol()));
    }
}
