package com.example.springb.services;

import com.example.springb.models.LecturaSensor;
import com.example.springb.repositories.LecturaSensorRepository;
import com.example.springb.repositories.SensorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Lecturas de los sensores (tabla lecturas_sensor de Neon). Cada lectura nueva marca el sensor
 * "en línea" y, si es la más reciente, actualiza el nivel actual del depósito.
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class LecturaSensorService {

    private final LecturaSensorRepository lecturas;
    private final SensorRepository sensores;

    public LecturaSensorService(LecturaSensorRepository lecturas, SensorRepository sensores) {
        this.lecturas = lecturas;
        this.sensores = sensores;
    }

    public List<LecturaSensor> obtenerTodas() {
        return lecturas.listar();
    }

    public List<LecturaSensor> obtenerPorSensor(Long idSensor) {
        return lecturas.listarPorSensor(idSensor);
    }

    public List<LecturaSensor> obtenerPorDeposito(Long idDeposito) {
        return lecturas.listarPorDeposito(idDeposito);
    }

    /** 404 si la lectura no existe. */
    public LecturaSensor obtener(Long id) {
        return lecturas.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la lectura con id " + id));
    }

    /** Registra la lectura (con la hora actual si no se manda). 400 si un dato no es válido. */
    @Transactional
    public LecturaSensor crear(LecturaSensor datos) {
        if (datos == null || datos.getIdSensor() == null || sensores.buscarPorId(datos.getIdSensor()).isEmpty()) {
            throw error("El sensor seleccionado no existe");
        }
        LecturaSensor nueva = validar(datos, datos.getIdSensor());
        if (nueva.getFechaHora() == null) {
            nueva.setFechaHora(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }
        LecturaSensor creada = lecturas.crear(nueva);
        sensores.registrarConexion(creada.getIdSensor(), creada.getFechaHora(), SensorService.EN_LINEA);
        lecturas.actualizarNivelDeposito(creada.getIdLectura());
        return lecturas.buscarPorId(creada.getIdLectura()).orElseThrow();
    }

    /** Corrige una lectura (el sensor no cambia). 404 si no existe y 400 si un dato no es válido. */
    @Transactional
    public LecturaSensor actualizar(Long id, LecturaSensor datos) {
        LecturaSensor actual = obtener(id);
        LecturaSensor cambios = validar(datos, actual.getIdSensor());
        if (cambios.getFechaHora() == null) {
            cambios.setFechaHora(actual.getFechaHora());
        }
        lecturas.actualizar(id, cambios);
        lecturas.actualizarNivelDeposito(id);
        return obtener(id);
    }

    /** Borra la lectura. 404 si no existe. */
    public void eliminar(Long id) {
        obtener(id);
        lecturas.eliminar(id);
    }

    private LecturaSensor validar(LecturaSensor d, Long idSensor) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getNivelAguaLitros() == null && d.getTemperatura() == null) {
            throw error("Manda nivelAguaLitros, temperatura o los dos");
        }
        if (d.getNivelAguaLitros() != null) {
            if (d.getNivelAguaLitros() < 0) {
                throw error("nivelAguaLitros no puede ser negativo");
            }
            lecturas.capacidadDelDeposito(idSensor).ifPresent(capacidad -> {
                if (d.getNivelAguaLitros() > capacidad) {
                    throw error("nivelAguaLitros no puede ser mayor que la capacidad del depósito (" + capacidad + " L)");
                }
            });
        }
        if (d.getTemperatura() != null && (d.getTemperatura() < -50 || d.getTemperatura() > 100)) {
            throw error("temperatura debe estar entre -50 y 100 °C");
        }
        if (d.getFechaHora() != null && d.getFechaHora().isAfter(LocalDateTime.now())) {
            throw error("fechaHora no puede ser futura");
        }
        if (d.getObservaciones() != null && d.getObservaciones().trim().length() > 255) {
            throw error("observaciones tiene máximo 255 caracteres");
        }
        String nota = d.getObservaciones() == null || d.getObservaciones().isBlank() ? null : d.getObservaciones().trim();
        return new LecturaSensor(null, idSensor, null, d.getFechaHora(), d.getNivelAguaLitros(), null,
                d.getTemperatura(), nota);
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
