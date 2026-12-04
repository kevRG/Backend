package com.example.springb.models;

/**
 * Suministro de una colonia para la consulta pública de la portada: suma de capacidad y nivel
 * de sus depósitos. porcentaje es null si la colonia no tiene depósitos con capacidad.
 */
public class SuministroColonia {
    private Long idColonia;
    private String nombreColonia;
    private String estado;
    private int depositos;
    private double capacidadLitros;
    private double nivelLitros;
    private Integer porcentaje;
    private int depositosCriticos;

    public SuministroColonia() {}

    public SuministroColonia(Long idColonia, String nombreColonia, String estado, int depositos,
                             double capacidadLitros, double nivelLitros, Integer porcentaje, int depositosCriticos) {
        this.idColonia = idColonia;
        this.nombreColonia = nombreColonia;
        this.estado = estado;
        this.depositos = depositos;
        this.capacidadLitros = capacidadLitros;
        this.nivelLitros = nivelLitros;
        this.porcentaje = porcentaje;
        this.depositosCriticos = depositosCriticos;
    }

    public Long getIdColonia() { return idColonia; }
    public void setIdColonia(Long idColonia) { this.idColonia = idColonia; }

    public String getNombreColonia() { return nombreColonia; }
    public void setNombreColonia(String nombreColonia) { this.nombreColonia = nombreColonia; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getDepositos() { return depositos; }
    public void setDepositos(int depositos) { this.depositos = depositos; }

    public double getCapacidadLitros() { return capacidadLitros; }
    public void setCapacidadLitros(double capacidadLitros) { this.capacidadLitros = capacidadLitros; }

    public double getNivelLitros() { return nivelLitros; }
    public void setNivelLitros(double nivelLitros) { this.nivelLitros = nivelLitros; }

    public Integer getPorcentaje() { return porcentaje; }
    public void setPorcentaje(Integer porcentaje) { this.porcentaje = porcentaje; }

    public int getDepositosCriticos() { return depositosCriticos; }
    public void setDepositosCriticos(int depositosCriticos) { this.depositosCriticos = depositosCriticos; }
}
