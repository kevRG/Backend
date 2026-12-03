package com.example.springb.security;

/**
 * Nombres de los roles, iguales a los de la tabla roles y a permisos.js del front.
 */
public final class Roles {

    public static final String ADMIN = "administrador";
    public static final String TECNICO = "tecnico";
    public static final String CIUDADANO = "ciudadano";

    public static final String POR_DEFECTO = CIUDADANO;

    private Roles() {
    }
}
