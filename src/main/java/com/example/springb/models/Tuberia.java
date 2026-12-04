package com.example.springb.models;

import java.time.LocalDate;

/**
 * Tabla tuberias. nombreRed sale de redes_hidraulicas (JOIN). También sirve como cuerpo
 * de la petición para crear o editar (idTuberia y nombreRed se ignoran).
 */
public class Tuberia {
    private Long idTuberia;
    private Long idRed;
    private String nombreRed;
    private String codigoTuberia;
    private String material;
    private Double diametro;
    private Double longitudMetros;
    private LocalDate fechaInstalacion;
    private String estado;
    private String ubicacion;

    public Tuberia() {}

    public Tuberia(Long idTuberia, Long idRed, String nombreRed, String codigoTuberia, String material,
                   Double diametro, Double longitudMetros, LocalDate fechaInstalacion, String estado,
                   String ubicacion) {
        this.idTuberia = idTuberia;
        this.idRed = idRed;
        this.nombreRed = nombreRed;
        this.codigoTuberia = codigoTuberia;
        this.material = material;
        this.diametro = diametro;
        this.longitudMetros = longitudMetros;
        this.fechaInstalacion = fechaInstalacion;
        this.estado = estado;
        this.ubicacion = ubicacion;
    }

    public Long getIdTuberia() { return idTuberia; }
    public void setIdTuberia(Long idTuberia) { this.idTuberia = idTuberia; }

    public Long getIdRed() { return idRed; }
    public void setIdRed(Long idRed) { this.idRed = idRed; }

    public String getNombreRed() { return nombreRed; }
    public void setNombreRed(String nombreRed) { this.nombreRed = nombreRed; }

    public String getCodigoTuberia() { return codigoTuberia; }
    public void setCodigoTuberia(String codigoTuberia) { this.codigoTuberia = codigoTuberia; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public Double getDiametro() { return diametro; }
    public void setDiametro(Double diametro) { this.diametro = diametro; }

    public Double getLongitudMetros() { return longitudMetros; }
    public void setLongitudMetros(Double longitudMetros) { this.longitudMetros = longitudMetros; }

    public LocalDate getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(LocalDate fechaInstalacion) { this.fechaInstalacion = fechaInstalacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
}
