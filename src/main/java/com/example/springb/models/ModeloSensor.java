package com.example.springb.models;

/**
 * Tabla modelos_sensor: catálogo de marcas y modelos de sensores. También sirve como cuerpo
 * de la petición para crear o editar (idModelo se ignora).
 */
public class ModeloSensor {
    private Long idModelo;
    private String marca;
    private String modelo;
    private String tipoSensor;

    public ModeloSensor() {}

    public ModeloSensor(Long idModelo, String marca, String modelo, String tipoSensor) {
        this.idModelo = idModelo;
        this.marca = marca;
        this.modelo = modelo;
        this.tipoSensor = tipoSensor;
    }

    public Long getIdModelo() { return idModelo; }
    public void setIdModelo(Long idModelo) { this.idModelo = idModelo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getTipoSensor() { return tipoSensor; }
    public void setTipoSensor(String tipoSensor) { this.tipoSensor = tipoSensor; }
}
