package com.example.springb.models;

/**
 * Tabla municipios. También sirve como cuerpo de la petición para crear o editar
 * (idMunicipio se ignora).
 */
public class Municipio {
    private Long idMunicipio;
    private String nombreMunicipio;

    public Municipio() {}

    public Municipio(Long idMunicipio, String nombreMunicipio) {
        this.idMunicipio = idMunicipio;
        this.nombreMunicipio = nombreMunicipio;
    }

    public Long getIdMunicipio() { return idMunicipio; }
    public void setIdMunicipio(Long idMunicipio) { this.idMunicipio = idMunicipio; }

    public String getNombreMunicipio() { return nombreMunicipio; }
    public void setNombreMunicipio(String nombreMunicipio) { this.nombreMunicipio = nombreMunicipio; }
}
