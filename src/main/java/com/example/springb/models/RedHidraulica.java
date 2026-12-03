package com.example.springb.models;

import java.time.LocalDate;

/**
 * Tabla redes_hidraulicas. También sirve como cuerpo de la petición para crear o editar
 * (idRed se ignora).
 */
public class RedHidraulica {
    private Long idRed;
    private String nombreRed;
    private String tipoRed;
    private Double longitudMetros;
    private LocalDate fechaInstalacion;
    private String estado;
    private String descripcion;

    public RedHidraulica() {}

    public RedHidraulica(Long idRed, String nombreRed, String tipoRed, Double longitudMetros,
                         LocalDate fechaInstalacion, String estado, String descripcion) {
        this.idRed = idRed;
        this.nombreRed = nombreRed;
        this.tipoRed = tipoRed;
        this.longitudMetros = longitudMetros;
        this.fechaInstalacion = fechaInstalacion;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    public Long getIdRed() { return idRed; }
    public void setIdRed(Long idRed) { this.idRed = idRed; }

    public String getNombreRed() { return nombreRed; }
    public void setNombreRed(String nombreRed) { this.nombreRed = nombreRed; }

    public String getTipoRed() { return tipoRed; }
    public void setTipoRed(String tipoRed) { this.tipoRed = tipoRed; }

    public Double getLongitudMetros() { return longitudMetros; }
    public void setLongitudMetros(Double longitudMetros) { this.longitudMetros = longitudMetros; }

    public LocalDate getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(LocalDate fechaInstalacion) { this.fechaInstalacion = fechaInstalacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
