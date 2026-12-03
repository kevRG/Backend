package com.example.springb.models;

import java.time.LocalDate;

/**
 * Tabla redes_colonias: qué colonias abastece cada red. nombreRed y nombreColonia salen de
 * redes_hidraulicas y colonias (JOIN). También sirve como cuerpo de la petición para crear.
 */
public class RedColonia {
    private Long idRed;
    private String nombreRed;
    private Long idColonia;
    private String nombreColonia;
    private LocalDate fechaInicioServicio;

    public RedColonia() {}

    public RedColonia(Long idRed, String nombreRed, Long idColonia, String nombreColonia,
                      LocalDate fechaInicioServicio) {
        this.idRed = idRed;
        this.nombreRed = nombreRed;
        this.idColonia = idColonia;
        this.nombreColonia = nombreColonia;
        this.fechaInicioServicio = fechaInicioServicio;
    }

    public Long getIdRed() { return idRed; }
    public void setIdRed(Long idRed) { this.idRed = idRed; }

    public String getNombreRed() { return nombreRed; }
    public void setNombreRed(String nombreRed) { this.nombreRed = nombreRed; }

    public Long getIdColonia() { return idColonia; }
    public void setIdColonia(Long idColonia) { this.idColonia = idColonia; }

    public String getNombreColonia() { return nombreColonia; }
    public void setNombreColonia(String nombreColonia) { this.nombreColonia = nombreColonia; }

    public LocalDate getFechaInicioServicio() { return fechaInicioServicio; }
    public void setFechaInicioServicio(LocalDate fechaInicioServicio) { this.fechaInicioServicio = fechaInicioServicio; }
}
