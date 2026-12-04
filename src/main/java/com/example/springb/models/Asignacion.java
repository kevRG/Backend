package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla asignaciones_tecnico: qué técnico atiende qué reporte. nombreTecnico sale de la cuenta
 * del técnico (JOIN a tecnicos y usuarios).
 */
public class Asignacion {
    private Long idAsignacion;
    private Long idReporte;
    private Long idTecnico;
    private String nombreTecnico;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaTermino;
    private String observaciones;
    private String estado;
    private String resultadoAtencion;

    public Asignacion() {}

    public Asignacion(Long idAsignacion, Long idReporte, Long idTecnico, String nombreTecnico,
                      LocalDateTime fechaAsignacion, LocalDateTime fechaInicio, LocalDateTime fechaTermino,
                      String observaciones, String estado, String resultadoAtencion) {
        this.idAsignacion = idAsignacion;
        this.idReporte = idReporte;
        this.idTecnico = idTecnico;
        this.nombreTecnico = nombreTecnico;
        this.fechaAsignacion = fechaAsignacion;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.observaciones = observaciones;
        this.estado = estado;
        this.resultadoAtencion = resultadoAtencion;
    }

    public Long getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(Long idAsignacion) { this.idAsignacion = idAsignacion; }

    public Long getIdReporte() { return idReporte; }
    public void setIdReporte(Long idReporte) { this.idReporte = idReporte; }

    public Long getIdTecnico() { return idTecnico; }
    public void setIdTecnico(Long idTecnico) { this.idTecnico = idTecnico; }

    public String getNombreTecnico() { return nombreTecnico; }
    public void setNombreTecnico(String nombreTecnico) { this.nombreTecnico = nombreTecnico; }

    public LocalDateTime getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDateTime fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaTermino() { return fechaTermino; }
    public void setFechaTermino(LocalDateTime fechaTermino) { this.fechaTermino = fechaTermino; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getResultadoAtencion() { return resultadoAtencion; }
    public void setResultadoAtencion(String resultadoAtencion) { this.resultadoAtencion = resultadoAtencion; }
}
