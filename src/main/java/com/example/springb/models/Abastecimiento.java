package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla abastecimientos: litros que una fuente entregó a un depósito. Incluye los nombres del
 * depósito, la fuente y el responsable (JOIN). Para crear o editar basta con idDeposito, idFuente,
 * fechaHora, litrosRecibidos y observaciones; el responsable es el usuario del token.
 */
public class Abastecimiento {
    private Long idAbastecimiento;
    private Long idDeposito;
    private String nombreDeposito;
    private Long idFuente;
    private String nombreFuente;
    private Long idUsuarioResponsable;
    private String nombreResponsable;
    private LocalDateTime fechaHora;
    private Double litrosRecibidos;
    private String observaciones;

    public Abastecimiento() {}

    public Abastecimiento(Long idAbastecimiento, Long idDeposito, String nombreDeposito, Long idFuente,
                          String nombreFuente, Long idUsuarioResponsable, String nombreResponsable,
                          LocalDateTime fechaHora, Double litrosRecibidos, String observaciones) {
        this.idAbastecimiento = idAbastecimiento;
        this.idDeposito = idDeposito;
        this.nombreDeposito = nombreDeposito;
        this.idFuente = idFuente;
        this.nombreFuente = nombreFuente;
        this.idUsuarioResponsable = idUsuarioResponsable;
        this.nombreResponsable = nombreResponsable;
        this.fechaHora = fechaHora;
        this.litrosRecibidos = litrosRecibidos;
        this.observaciones = observaciones;
    }

    public Long getIdAbastecimiento() { return idAbastecimiento; }
    public void setIdAbastecimiento(Long idAbastecimiento) { this.idAbastecimiento = idAbastecimiento; }

    public Long getIdDeposito() { return idDeposito; }
    public void setIdDeposito(Long idDeposito) { this.idDeposito = idDeposito; }

    public String getNombreDeposito() { return nombreDeposito; }
    public void setNombreDeposito(String nombreDeposito) { this.nombreDeposito = nombreDeposito; }

    public Long getIdFuente() { return idFuente; }
    public void setIdFuente(Long idFuente) { this.idFuente = idFuente; }

    public String getNombreFuente() { return nombreFuente; }
    public void setNombreFuente(String nombreFuente) { this.nombreFuente = nombreFuente; }

    public Long getIdUsuarioResponsable() { return idUsuarioResponsable; }
    public void setIdUsuarioResponsable(Long idUsuarioResponsable) { this.idUsuarioResponsable = idUsuarioResponsable; }

    public String getNombreResponsable() { return nombreResponsable; }
    public void setNombreResponsable(String nombreResponsable) { this.nombreResponsable = nombreResponsable; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Double getLitrosRecibidos() { return litrosRecibidos; }
    public void setLitrosRecibidos(Double litrosRecibidos) { this.litrosRecibidos = litrosRecibidos; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
