package com.example.springb.services;

import com.example.springb.models.RedHidraulica;
import com.example.springb.repositories.RedHidraulicaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de las redes hidráulicas (tabla redes_hidraulicas de Neon). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class RedHidraulicaService {

    private static final String ESTADO_INICIAL = "operativa";

    private final RedHidraulicaRepository redes;

    public RedHidraulicaService(RedHidraulicaRepository redes) {
        this.redes = redes;
    }

    public List<RedHidraulica> obtenerTodas() {
        return redes.listar();
    }

    /** 404 si la red no existe. */
    public RedHidraulica obtener(Long id) {
        return redes.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la red con id " + id));
    }

    /** Registra la red con estado "operativa" si no se manda. 400 si un dato no es válido y 409 si el nombre se repite. */
    public RedHidraulica crear(RedHidraulica datos) {
        RedHidraulica nueva = validar(datos, null);
        if (nueva.getEstado() == null) {
            nueva.setEstado(ESTADO_INICIAL);
        }
        return redes.crear(nueva);
    }

    /** Cambia los datos de la red. 404 si no existe, 400 si un dato no es válido y 409 si el nombre es de otra. */
    public RedHidraulica actualizar(Long id, RedHidraulica datos) {
        RedHidraulica actual = obtener(id);
        RedHidraulica cambios = validar(datos, id);
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        redes.actualizar(id, cambios);
        return obtener(id);
    }

    /** Borra la red. 404 si no existe y 409 si tiene tuberías, colonias, depósitos o mantenimientos. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            redes.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la red: tiene tuberías, colonias o mantenimientos relacionados");
        }
    }

    private RedHidraulica validar(RedHidraulica d, Long idActual) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(d.getNombreRed()) || d.getNombreRed().trim().length() > 100) {
            throw error("nombreRed es obligatorio y tiene máximo 100 caracteres");
        }
        if (d.getTipoRed() != null && d.getTipoRed().trim().length() > 50) {
            throw error("tipoRed tiene máximo 50 caracteres");
        }
        if (d.getLongitudMetros() != null && d.getLongitudMetros() < 0) {
            throw error("longitudMetros no puede ser negativa");
        }
        if (d.getFechaInstalacion() != null && d.getFechaInstalacion().isAfter(LocalDate.now())) {
            throw error("fechaInstalacion no puede ser futura");
        }
        if (d.getEstado() != null && d.getEstado().trim().length() > 20) {
            throw error("estado tiene máximo 20 caracteres");
        }
        if (d.getDescripcion() != null && d.getDescripcion().trim().length() > 255) {
            throw error("descripcion tiene máximo 255 caracteres");
        }
        String nombre = d.getNombreRed().trim();
        if (redes.existeNombre(nombre, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una red llamada " + nombre);
        }
        return new RedHidraulica(null, nombre, limpiar(d.getTipoRed()), d.getLongitudMetros(),
                d.getFechaInstalacion(), limpiar(d.getEstado()), limpiar(d.getDescripcion()));
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private String limpiar(String texto) {
        return estaVacio(texto) ? null : texto.trim();
    }
}
