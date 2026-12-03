package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla lecturas_sensor (las mediciones de nivel y temperatura). idDeposito sale del sensor y
 * porcentajeLlenado se calcula con la capacidad del depósito (JOIN). También sirve como cuerpo
 * de la petición para crear o editar.
 */
public class LecturaSensor {
    private Long idLectura;
    private Long idSensor;
    private Long idDeposito;
    private LocalDateTime fechaHora;
    private Double nivelAguaLitros;
    private Double porcentajeLlenado;
    private Double temperatura;
    private String observaciones;

    public LecturaSensor() {}

    public LecturaSensor(Long idLectura, Long idSensor, Long idDeposito, LocalDateTime fechaHora,
                         Double nivelAguaLitros, Double porcentajeLlenado, Double temperatura, String observaciones) {
        this.idLectura = idLectura;
        this.idSensor = idSensor;
        this.idDeposito = idDeposito;
        this.fechaHora = fechaHora;
        this.nivelAguaLitros = nivelAguaLitros;
        this.porcentajeLlenado = porcentajeLlenado;
        this.temperatura = temperatura;
        this.observaciones = observaciones;
    }

    public Long getIdLectura() { return idLectura; }
    public void setIdLectura(Long idLectura) { this.idLectura = idLectura; }

    public Long getIdSensor() { return idSensor; }
    public void setIdSensor(Long idSensor) { this.idSensor = idSensor; }

    public Long getIdDeposito() { return idDeposito; }
    public void setIdDeposito(Long idDeposito) { this.idDeposito = idDeposito; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Double getNivelAguaLitros() { return nivelAguaLitros; }
    public void setNivelAguaLitros(Double nivelAguaLitros) { this.nivelAguaLitros = nivelAguaLitros; }

    public Double getPorcentajeLlenado() { return porcentajeLlenado; }
    public void setPorcentajeLlenado(Double porcentajeLlenado) { this.porcentajeLlenado = porcentajeLlenado; }

    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
