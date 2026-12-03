package com.example.springb.models;

/**
 * Tabla fuentes_abastecimiento (pozos, manantiales, plantas). También sirve como cuerpo
 * de la petición para crear o editar (idFuente se ignora).
 */
public class FuenteAbastecimiento {
    private Long idFuente;
    private String nombreFuente;
    private String tipoFuente;
    private String ubicacion;
    private Double capacidadSuministroLitros;
    private String descripcion;
    private String estado;

    public FuenteAbastecimiento() {}

    public FuenteAbastecimiento(Long idFuente, String nombreFuente, String tipoFuente, String ubicacion,
                                Double capacidadSuministroLitros, String descripcion, String estado) {
        this.idFuente = idFuente;
        this.nombreFuente = nombreFuente;
        this.tipoFuente = tipoFuente;
        this.ubicacion = ubicacion;
        this.capacidadSuministroLitros = capacidadSuministroLitros;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public Long getIdFuente() { return idFuente; }
    public void setIdFuente(Long idFuente) { this.idFuente = idFuente; }

    public String getNombreFuente() { return nombreFuente; }
    public void setNombreFuente(String nombreFuente) { this.nombreFuente = nombreFuente; }

    public String getTipoFuente() { return tipoFuente; }
    public void setTipoFuente(String tipoFuente) { this.tipoFuente = tipoFuente; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public Double getCapacidadSuministroLitros() { return capacidadSuministroLitros; }
    public void setCapacidadSuministroLitros(Double capacidadSuministroLitros) { this.capacidadSuministroLitros = capacidadSuministroLitros; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
