package com.example.springb.dto;

import java.time.LocalDate;

public class CreateDepositoDTO {
    private String nombreDeposito;
    private Double capacidadLitros;
    private Double nivelActualLitros;
    private String tipoDeposito;
    private String ubicacion;
    private LocalDate fechaInstalacion;
    private String estado;
    /* La red que lo alimenta y su colonia: van juntas y deben estar ligadas en redes_colonias. */
    private Long idRed;
    private Long idColonia;

    public CreateDepositoDTO() {}

    public CreateDepositoDTO(String nombreDeposito, Double capacidadLitros, Double nivelActualLitros,
                             String tipoDeposito, String ubicacion, LocalDate fechaInstalacion, String estado) {
        this.nombreDeposito = nombreDeposito;
        this.capacidadLitros = capacidadLitros;
        this.nivelActualLitros = nivelActualLitros;
        this.tipoDeposito = tipoDeposito;
        this.ubicacion = ubicacion;
        this.fechaInstalacion = fechaInstalacion;
        this.estado = estado;
    }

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

    public Long getIdRed() { return idRed; }
    public void setIdRed(Long idRed) { this.idRed = idRed; }

    public Long getIdColonia() { return idColonia; }
    public void setIdColonia(Long idColonia) { this.idColonia = idColonia; }
}
