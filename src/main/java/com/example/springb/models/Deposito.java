package com.example.springb.models;

import java.time.LocalDate;

/**
 * Tabla depositos. idRed e idColonia forman la llave foránea hacia redes_colonias;
 * nombreColonia no es columna de depositos: se obtiene con JOIN a colonias.
 */
public class Deposito {
    private Long id;
    private Long idRed;
    private Long idColonia;
    private String nombreColonia;
    private String nombreDeposito;
    private Double capacidadLitros;
    private Double nivelActualLitros;
    private String tipoDeposito;
    private String ubicacion;
    private LocalDate fechaInstalacion;
    private String estado;

    public Deposito() {}

    public Deposito(Long id, Long idRed, Long idColonia, String nombreColonia, String nombreDeposito,
                    Double capacidadLitros, Double nivelActualLitros, String tipoDeposito, String ubicacion,
                    LocalDate fechaInstalacion, String estado) {
        this.id = id;
        this.idRed = idRed;
        this.idColonia = idColonia;
        this.nombreColonia = nombreColonia;
        this.nombreDeposito = nombreDeposito;
        this.capacidadLitros = capacidadLitros;
        this.nivelActualLitros = nivelActualLitros;
        this.tipoDeposito = tipoDeposito;
        this.ubicacion = ubicacion;
        this.fechaInstalacion = fechaInstalacion;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdRed() { return idRed; }
    public void setIdRed(Long idRed) { this.idRed = idRed; }

    public Long getIdColonia() { return idColonia; }
    public void setIdColonia(Long idColonia) { this.idColonia = idColonia; }

    public String getNombreColonia() { return nombreColonia; }
    public void setNombreColonia(String nombreColonia) { this.nombreColonia = nombreColonia; }

    public String getNombreDeposito() { return nombreDeposito; }
    public void setNombreDeposito(String nombreDeposito) { this.nombreDeposito = nombreDeposito; }

    public Double getCapacidadLitros() { return capacidadLitros; }
    public void setCapacidadLitros(Double capacidadLitros) { this.capacidadLitros = capacidadLitros; }

    public Double getNivelActualLitros() { return nivelActualLitros; }
    public void setNivelActualLitros(Double nivelActualLitros) { this.nivelActualLitros = nivelActualLitros; }

    public String getTipoDeposito() { return tipoDeposito; }
    public void setTipoDeposito(String tipoDeposito) { this.tipoDeposito = tipoDeposito; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public LocalDate getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(LocalDate fechaInstalacion) { this.fechaInstalacion = fechaInstalacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}