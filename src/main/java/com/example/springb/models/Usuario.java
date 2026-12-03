package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla usuarios, como la regresa la API. No lleva la contraseña: el hash solo se usa en el login
 * (UsuarioAuth). rol sale de roles e idCiudadano de ciudadanos (null si la cuenta no es de ciudadano).
 */
public class Usuario {
    private Long idUsuario;
    private Long idRol;
    private String rol;
    private Long idCiudadano;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String nombreCompleto;
    private String correo;
    private String telefono;
    private LocalDateTime fechaRegistro;
    private String estado;

    public Usuario() {}

    public Usuario(Long idUsuario, Long idRol, String rol, Long idCiudadano, String nombre, String apellidoPaterno,
                   String apellidoMaterno, String nombreCompleto, String correo, String telefono,
                   LocalDateTime fechaRegistro, String estado) {
        this.idUsuario = idUsuario;
        this.idRol = idRol;
        this.rol = rol;
        this.idCiudadano = idCiudadano;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.telefono = telefono;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public Long getIdRol() { return idRol; }
    public void setIdRol(Long idRol) { this.idRol = idRol; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Long getIdCiudadano() { return idCiudadano; }
    public void setIdCiudadano(Long idCiudadano) { this.idCiudadano = idCiudadano; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }

    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}