package com.example.springb.dto;

public record LoginResponse(
        String token,
        UsuarioResponse user) {
}
