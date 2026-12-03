package com.example.springb.models;

/**
 * Tabla especialidades: catálogo de especialidades de los técnicos.
 */
public class Especialidad {
    private Long idEspecialidad;
    private String especialidad;

    public Especialidad() {}

    public Especialidad(Long idEspecialidad, String especialidad) {
        this.idEspecialidad = idEspecialidad;
        this.especialidad = especialidad;
    }

    public Long getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Long idEspecialidad) { this.idEspecialidad = idEspecialidad; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
}
