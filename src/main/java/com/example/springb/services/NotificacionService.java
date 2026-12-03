package com.example.springb.services;

import com.example.springb.models.Notificacion;
import com.example.springb.repositories.NotificacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Alertas para el personal (tabla notificaciones de Neon): las de sensores llevan idSensor y las
 * de reportes idReporte. La tabla no guarda destinatario, así que son las mismas para todo el
 * personal. Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class NotificacionService {

    private static final String ACTIVA = "activa";

    private final NotificacionRepository notificaciones;

    public NotificacionService(NotificacionRepository notificaciones) {
        this.notificaciones = notificaciones;
    }

    public List<Notificacion> obtenerTodas() {
        return notificaciones.listar();
    }

    /** Solo las leídas (true) o solo las pendientes (false). */
    public List<Notificacion> obtenerPorLeida(boolean leida) {
        return notificaciones.listarPorLeida(leida);
    }

    /** 404 si la notificación no existe. */
    public Notificacion obtener(Long id) {
        return notificaciones.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la notificación con id " + id));
    }

    /** La crea sin leer y con estado "activa" si no se manda. 400 si un dato no es válido. */
    public Notificacion crear(Notificacion datos) {
        Notificacion nueva = validar(datos);
        if (nueva.getEstado() == null) {
            nueva.setEstado(ACTIVA);
        }
        return notificaciones.crear(nueva);
    }

    /** Conserva el estado si no se manda. 404 si no existe y 400 si un dato no es válido. */
    public Notificacion actualizar(Long id, Notificacion datos) {
        Notificacion actual = obtener(id);
        Notificacion cambios = validar(datos);
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        notificaciones.actualizar(id, cambios);
        return obtener(id);
    }

    /** Marca una notificación como leída (o no leída). 404 si no existe. */
    public Notificacion marcarLeida(Long id, boolean leida) {
        obtener(id);
        notificaciones.marcarLeida(id, leida);
        return obtener(id);
    }

    /** Marca como leídas todas las pendientes y regresa cuántas cambió. */
    public int marcarTodasLeidas() {
        return notificaciones.marcarTodasLeidas();
    }

    /** 404 si no existe. */
    public void eliminar(Long id) {
        obtener(id);
        notificaciones.eliminar(id);
    }

    private Notificacion validar(Notificacion d) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getIdSensor() != null && !notificaciones.existeSensor(d.getIdSensor())) {
            throw error("El sensor seleccionado no existe");
        }
        if (d.getIdReporte() != null && !notificaciones.existeReporte(d.getIdReporte())) {
            throw error("El reporte seleccionado no existe");
        }
        if (estaVacio(d.getTipoAlerta()) || d.getTipoAlerta().trim().length() > 50) {
            throw error("tipoAlerta es obligatorio y tiene máximo 50 caracteres");
        }
        if (estaVacio(d.getMensaje()) || d.getMensaje().trim().length() > 255) {
            throw error("mensaje es obligatorio y tiene máximo 255 caracteres");
        }
        if (d.getEstado() != null && d.getEstado().trim().length() > 20) {
            throw error("estado tiene máximo 20 caracteres");
        }
        Notificacion limpia = new Notificacion();
        limpia.setIdSensor(d.getIdSensor());
        limpia.setIdReporte(d.getIdReporte());
        limpia.setTipoAlerta(d.getTipoAlerta().trim());
        limpia.setMensaje(d.getMensaje().trim());
        limpia.setEstado(estaVacio(d.getEstado()) ? null : d.getEstado().trim());
        return limpia;
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
