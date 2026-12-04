package com.example.springb.services;

import com.example.springb.models.Sensor;
import com.example.springb.repositories.SensorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de los sensores (tabla sensores de Neon). Un sensor nuevo queda "sin conexión" hasta
 * que llega su primera lectura. Los errores se lanzan como ResponseStatusException.
 */
@Service
public class SensorService {

    public static final String EN_LINEA = "en línea";
    public static final String SIN_CONEXION = "sin conexión";
    /** Mismos valores que usa el front para mostrar el estado del sensor. */
    private static final List<String> ESTADOS = List.of(EN_LINEA, SIN_CONEXION, "en mantenimiento");

    private final SensorRepository sensores;

    public SensorService(SensorRepository sensores) {
        this.sensores = sensores;
    }

    public List<Sensor> obtenerTodos() {
        return sensores.listar();
    }

    public List<Sensor> obtenerPorDeposito(Long idDeposito) {
        return sensores.listarPorDeposito(idDeposito);
    }

    /** 404 si el sensor no existe. */
    public Sensor obtener(Long id) {
        return sensores.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el sensor con id " + id));
    }

    /** Instala el sensor en el depósito (fecha de hoy si no se manda). 400 si un dato no es válido. */
    public Sensor crear(Sensor datos) {
        Sensor nuevo = validar(datos);
        if (nuevo.getFechaInstalacion() == null) {
            nuevo.setFechaInstalacion(LocalDate.now());
        }
        if (nuevo.getEstado() == null) {
            nuevo.setEstado(SIN_CONEXION);
        }
        return sensores.crear(nuevo);
    }

    /** Cambia depósito, modelo, fecha y estado. 404 si no existe y 400 si un dato no es válido. */
    public Sensor actualizar(Long id, Sensor datos) {
        Sensor actual = obtener(id);
        Sensor cambios = validar(datos);
        if (cambios.getFechaInstalacion() == null) {
            cambios.setFechaInstalacion(actual.getFechaInstalacion());
        }
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        sensores.actualizar(id, cambios);
        return obtener(id);
    }

    /** Borra el sensor. 404 si no existe y 409 si tiene lecturas, notificaciones o mantenimientos. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            sensores.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el sensor: tiene lecturas, notificaciones o mantenimientos. Mejor cambia su estado");
        }
    }

    private Sensor validar(Sensor d) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getIdDeposito() == null || !sensores.existeDeposito(d.getIdDeposito())) {
            throw error("El depósito seleccionado no existe");
        }
        if (d.getIdModelo() == null || !sensores.existeModelo(d.getIdModelo())) {
            throw error("El modelo de sensor seleccionado no existe");
        }
        if (d.getFechaInstalacion() != null && d.getFechaInstalacion().isAfter(LocalDate.now())) {
            throw error("fechaInstalacion no puede ser futura");
        }
        String estado = d.getEstado() == null || d.getEstado().isBlank() ? null : d.getEstado().trim();
        if (estado != null && !ESTADOS.contains(estado)) {
            throw error("estado debe ser uno de: " + String.join(", ", ESTADOS));
        }
        Sensor limpio = new Sensor();
        limpio.setIdDeposito(d.getIdDeposito());
        limpio.setIdModelo(d.getIdModelo());
        limpio.setFechaInstalacion(d.getFechaInstalacion());
        limpio.setEstado(estado);
        return limpio;
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
