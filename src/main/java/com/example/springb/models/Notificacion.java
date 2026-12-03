package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Tabla notificaciones: alertas de sensores o de reportes para el personal. idDeposito y
 * nombreDeposito salen del sensor (JOIN) para que el front pueda ligar la alerta al depósito.
 * Para crear o editar basta con idSensor, idReporte, tipoAlerta, mensaje y estado.
 */
public class Notificacion {
    private Long idNotificacion;
    private Long idSensor;
    private Long idDeposito;
    private String nombreDeposito;
    private Long idReporte;
    private String tipoAlerta;
    private String mensaje;
    private LocalDateTime fechaHora;
    private Boolean leida;
    private String estado;

    public Notificacion() {}

    public Notificacion(Long idNotificacion, Long idSensor, Long idDeposito, String nombreDeposito, Long idReporte,
                        String tipoAlerta, String mensaje, LocalDateTime fechaHora, Boolean leida, String estado) {
        this.idNotificacion = idNotificacion;
        this.idSensor = idSensor;
        this.idDeposito = idDeposito;
        this.nombreDeposito = nombreDeposito;
        this.idReporte = idReporte;
        this.tipoAlerta = tipoAlerta;
        this.mensaje = mensaje;
        this.fechaHora = fechaHora;
        this.leida = leida;
        this.estado = estado;
    }

    public Long getIdNotificacion() { return idNotificacion; }
    public void setIdNotificacion(Long idNotificacion) { this.idNotificacion = idNotificacion; }

    public Long getIdSensor() { return idSensor; }
    public void setIdSensor(Long idSensor) { this.idSensor = idSensor; }

    public Long getIdDeposito() { return idDeposito; }
    public void setIdDeposito(Long idDeposito) { this.idDeposito = idDeposito; }

    public String getNombreDeposito() { return nombreDeposito; }
    public void setNombreDeposito(String nombreDeposito) { this.nombreDeposito = nombreDeposito; }

    public Long getIdReporte() { return idReporte; }
    public void setIdReporte(Long idReporte) { this.idReporte = idReporte; }

    public String getTipoAlerta() { return tipoAlerta; }
    public void setTipoAlerta(String tipoAlerta) { this.tipoAlerta = tipoAlerta; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Boolean getLeida() { return leida; }
    public void setLeida(Boolean leida) { this.leida = leida; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
