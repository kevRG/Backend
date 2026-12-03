package com.example.springb.services;

import com.example.springb.models.RedColonia;
import com.example.springb.repositories.RedColoniaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Qué colonias abastece cada red (tabla redes_colonias de Neon). Los depósitos solo pueden
 * ligarse a una red y colonia que estén aquí. Los errores se lanzan como ResponseStatusException.
 */
@Service
public class RedColoniaService {

    private final RedColoniaRepository relaciones;

    public RedColoniaService(RedColoniaRepository relaciones) {
        this.relaciones = relaciones;
    }

    public List<RedColonia> obtenerTodas() {
        return relaciones.listar();
    }

    public List<RedColonia> obtenerPorRed(Long idRed) {
        return relaciones.listarPorRed(idRed);
    }

    public List<RedColonia> obtenerPorColonia(Long idColonia) {
        return relaciones.listarPorColonia(idColonia);
    }

    /** 404 si la red no abastece a esa colonia. */
    public RedColonia obtener(Long idRed, Long idColonia) {
        return relaciones.buscar(idRed, idColonia)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La red " + idRed + " no abastece a la colonia " + idColonia));
    }

    /** Liga la red con la colonia. 400 si la red o la colonia no existen y 409 si ya estaban ligadas. */
    public RedColonia crear(RedColonia datos) {
        if (datos == null || datos.getIdRed() == null || datos.getIdColonia() == null) {
            throw error("idRed e idColonia son obligatorios");
        }
        if (!relaciones.existeRed(datos.getIdRed())) {
            throw error("No existe la red con id " + datos.getIdRed());
        }
        if (!relaciones.existeColonia(datos.getIdColonia())) {
            throw error("No existe la colonia con id " + datos.getIdColonia());
        }
        validarFecha(datos.getFechaInicioServicio());
        if (relaciones.buscar(datos.getIdRed(), datos.getIdColonia()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La red " + datos.getIdRed() + " ya abastece a la colonia " + datos.getIdColonia());
        }
        LocalDate fecha = datos.getFechaInicioServicio() != null ? datos.getFechaInicioServicio() : LocalDate.now();
        return relaciones.crear(datos.getIdRed(), datos.getIdColonia(), fecha);
    }

    /** Cambia la fecha de inicio del servicio. 404 si la relación no existe y 400 si la fecha es futura. */
    public RedColonia actualizar(Long idRed, Long idColonia, LocalDate fechaInicioServicio) {
        obtener(idRed, idColonia);
        if (fechaInicioServicio == null) {
            throw error("fechaInicioServicio es obligatoria");
        }
        validarFecha(fechaInicioServicio);
        relaciones.actualizarFecha(idRed, idColonia, fechaInicioServicio);
        return obtener(idRed, idColonia);
    }

    /** Quita la relación. 404 si no existe y 409 si hay depósitos o calendarios con esa red y colonia. */
    public void eliminar(Long idRed, Long idColonia) {
        obtener(idRed, idColonia);
        try {
            relaciones.eliminar(idRed, idColonia);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede quitar: hay depósitos o calendarios de abastecimiento con esa red y colonia");
        }
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            throw error("fechaInicioServicio no puede ser futura");
        }
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
