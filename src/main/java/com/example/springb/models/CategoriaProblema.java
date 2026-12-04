package com.example.springb.models;

/**
 * Tabla categorias_problema: el tipo de problema que se elige al levantar un reporte.
 */
public class CategoriaProblema {
    private Long idCategoria;
    private String nombreCategoria;
    private String descripcion;
    private String nivelGravedad;
    private String estado;

    public CategoriaProblema() {}

    public CategoriaProblema(Long idCategoria, String nombreCategoria, String descripcion,
                             String nivelGravedad, String estado) {
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
        this.descripcion = descripcion;
        this.nivelGravedad = nivelGravedad;
        this.estado = estado;
    }

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getNivelGravedad() { return nivelGravedad; }
    public void setNivelGravedad(String nivelGravedad) { this.nivelGravedad = nivelGravedad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
