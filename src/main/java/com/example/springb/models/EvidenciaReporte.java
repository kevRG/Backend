package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla evidencias_reporte: fotografías de un reporte. Para crear o editar basta con
 * urlFotografia y descripcion (el reporte sale de la ruta).
 */
public class EvidenciaReporte {
    private Long idEvidencia;
    private Long idReporte;
    private String urlFotografia;
    private String descripcion;
    private LocalDateTime fechaCarga;

    public EvidenciaReporte() {}

    public EvidenciaReporte(Long idEvidencia, Long idReporte, String urlFotografia, String descripcion,
                            LocalDateTime fechaCarga) {
        this.idEvidencia = idEvidencia;
        this.idReporte = idReporte;
        this.urlFotografia = urlFotografia;
        this.descripcion = descripcion;
        this.fechaCarga = fechaCarga;
    }

    public Long getIdEvidencia() { return idEvidencia; }
    public void setIdEvidencia(Long idEvidencia) { this.idEvidencia = idEvidencia; }

    public Long getIdReporte() { return idReporte; }
    public void setIdReporte(Long idReporte) { this.idReporte = idReporte; }

    public String getUrlFotografia() { return urlFotografia; }
    public void setUrlFotografia(String urlFotografia) { this.urlFotografia = urlFotografia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaCarga() { return fechaCarga; }
    public void setFechaCarga(LocalDateTime fechaCarga) { this.fechaCarga = fechaCarga; }
}
