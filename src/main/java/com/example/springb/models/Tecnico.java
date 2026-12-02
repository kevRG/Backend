package com.example.springb.models;

import java.time.LocalDate;

/**
 * Tabla tecnicos. La tabla solo guarda idUsuario, idEspecialidad, fechaContratacion y disponibilidad;
 * nombre, apellidos, teléfono y correo salen de usuarios, y especialidad de especialidades (JOIN).
 */
public class Tecnico {
    private Long id;
    private Long idUsuario;
    private Long idEspecialidad;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;
    private String especialidad;
    private LocalDate fechaContratacion;
    private String disponibilidad;

    public Tecnico() {}

    public Tecnico(Long id, Long idUsuario, Long idEspecialidad, String nombre, String apellidos, String telefono,
                   String correo, String especialidad, LocalDate fechaContratacion, String disponibilidad) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idEspecialidad = idEspecialidad;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.especialidad = especialidad;
        this.fechaContratacion = fechaContratacion;
        this.disponibilidad = disponibilidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public Long getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Long idEspecialidad) { this.idEspecialidad = idEspecialidad; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public LocalDate getFechaContratacion() { return fechaContratacion; }
    public void setFechaContratacion(LocalDate fechaContratacion) { this.fechaContratacion = fechaContratacion; }

    public String getDisponibilidad() { return disponibilidad; }
    public void setDisponibilidad(String disponibilidad) { this.disponibilidad = disponibilidad; }
}