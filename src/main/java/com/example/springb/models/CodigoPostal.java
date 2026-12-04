package com.example.springb.models;

/**
 * Tabla codigo_postal con el nombre de su municipio (JOIN a municipios). Para crear o editar
 * basta con codigoPostal e idMunicipio.
 */
public class CodigoPostal {
    private String codigoPostal;
    private Long idMunicipio;
    private String nombreMunicipio;

    public CodigoPostal() {}

    public CodigoPostal(String codigoPostal, Long idMunicipio, String nombreMunicipio) {
        this.codigoPostal = codigoPostal;
        this.idMunicipio = idMunicipio;
        this.nombreMunicipio = nombreMunicipio;
    }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public Long getIdMunicipio() { return idMunicipio; }
    public void setIdMunicipio(Long idMunicipio) { this.idMunicipio = idMunicipio; }

    public String getNombreMunicipio() { return nombreMunicipio; }
    public void setNombreMunicipio(String nombreMunicipio) { this.nombreMunicipio = nombreMunicipio; }
}
