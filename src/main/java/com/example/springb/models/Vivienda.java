package com.example.springb.models;

/**
 * Tabla viviendas. nombreColonia sale de colonias (JOIN). También sirve como cuerpo
 * de la petición para crear o editar (idVivienda y nombreColonia se ignoran).
 */
public class Vivienda {
    private Long idVivienda;
    private Long idColonia;
    private String nombreColonia;
    private Long idCiudadano;
    private String calle;
    private String numeroExterior;
    private String numeroInterior;
    private String referencia;
    private Integer numeroHabitantes;
    private String tipoVivienda;

    public Vivienda() {}

    public Vivienda(Long idVivienda, Long idColonia, String nombreColonia, Long idCiudadano, String calle,
                    String numeroExterior, String numeroInterior, String referencia,
                    Integer numeroHabitantes, String tipoVivienda) {
        this.idVivienda = idVivienda;
        this.idColonia = idColonia;
        this.nombreColonia = nombreColonia;
        this.idCiudadano = idCiudadano;
        this.calle = calle;
        this.numeroExterior = numeroExterior;
        this.numeroInterior = numeroInterior;
        this.referencia = referencia;
        this.numeroHabitantes = numeroHabitantes;
        this.tipoVivienda = tipoVivienda;
    }

    public Long getIdVivienda() { return idVivienda; }
    public void setIdVivienda(Long idVivienda) { this.idVivienda = idVivienda; }

    public Long getIdColonia() { return idColonia; }
    public void setIdColonia(Long idColonia) { this.idColonia = idColonia; }

    public String getNombreColonia() { return nombreColonia; }
    public void setNombreColonia(String nombreColonia) { this.nombreColonia = nombreColonia; }

    public Long getIdCiudadano() { return idCiudadano; }
    public void setIdCiudadano(Long idCiudadano) { this.idCiudadano = idCiudadano; }

    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }

    public String getNumeroExterior() { return numeroExterior; }
    public void setNumeroExterior(String numeroExterior) { this.numeroExterior = numeroExterior; }

    public String getNumeroInterior() { return numeroInterior; }
    public void setNumeroInterior(String numeroInterior) { this.numeroInterior = numeroInterior; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public Integer getNumeroHabitantes() { return numeroHabitantes; }
    public void setNumeroHabitantes(Integer numeroHabitantes) { this.numeroHabitantes = numeroHabitantes; }

    public String getTipoVivienda() { return tipoVivienda; }
    public void setTipoVivienda(String tipoVivienda) { this.tipoVivienda = tipoVivienda; }
}
