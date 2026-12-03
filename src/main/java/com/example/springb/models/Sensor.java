package com.example.springb.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tabla sensores. nombreDeposito sale de depositos y marca, modelo y tipoSensor de modelos_sensor
 * (JOIN). También sirve como cuerpo de la petición para crear o editar.
 */
public class Sensor {
    private Long idSensor;
    private Long idDeposito;
    private String nombreDeposito;
    private Long idModelo;
    private String marca;
    private String modelo;
    private String tipoSensor;
    private LocalDate fechaInstalacion;
    private LocalDateTime ultimaConexion;
    private String estado;

    public Sensor() {}

    public Sensor(Long idSensor, Long idDeposito, String nombreDeposito, Long idModelo, String marca, String modelo,
                  String tipoSensor, LocalDate fechaInstalacion, LocalDateTime ultimaConexion, String estado) {
        this.idSensor = idSensor;
        this.idDeposito = idDeposito;
        this.nombreDeposito = nombreDeposito;
        this.idModelo = idModelo;
        this.marca = marca;
        this.modelo = modelo;
        this.tipoSensor = tipoSensor;
        this.fechaInstalacion = fechaInstalacion;
        this.ultimaConexion = ultimaConexion;
        this.estado = estado;
    }

    public Long getIdSensor() { return idSensor; }
    public void setIdSensor(Long idSensor) { this.idSensor = idSensor; }

    public Long getIdDeposito() { return idDeposito; }
    public void setIdDeposito(Long idDeposito) { this.idDeposito = idDeposito; }

    public String getNombreDeposito() { return nombreDeposito; }
    public void setNombreDeposito(String nombreDeposito) { this.nombreDeposito = nombreDeposito; }

    public Long getIdModelo() { return idModelo; }
    public void setIdModelo(Long idModelo) { this.idModelo = idModelo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getTipoSensor() { return tipoSensor; }
    public void setTipoSensor(String tipoSensor) { this.tipoSensor = tipoSensor; }

    public LocalDate getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(LocalDate fechaInstalacion) { this.fechaInstalacion = fechaInstalacion; }

    public LocalDateTime getUltimaConexion() { return ultimaConexion; }
    public void setUltimaConexion(LocalDateTime ultimaConexion) { this.ultimaConexion = ultimaConexion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
