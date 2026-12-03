package com.example.springb.models;

/**
 * Tabla ciudadanos. La tabla solo guarda idUsuario; nombre, correo, teléfono y estado
 * salen de su cuenta en usuarios (JOIN).
 */
public class Ciudadano {
    private Long idCiudadano;
    private Long idUsuario;
    private String nombreCompleto;
    private String correo;
    private String telefono;
    private String estado;

    public Ciudadano() {}

    public Ciudadano(Long idCiudadano, Long idUsuario, String nombreCompleto, String correo,
                     String telefono, String estado) {
        this.idCiudadano = idCiudadano;
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.telefono = telefono;
        this.estado = estado;
    }

    public Long getIdCiudadano() { return idCiudadano; }
    public void setIdCiudadano(Long idCiudadano) { this.idCiudadano = idCiudadano; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
