package com.example.springb.services;

import com.example.springb.models.Tuberia;
import com.example.springb.repositories.TuberiaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de las tuberías (tabla tuberias de Neon). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class TuberiaService {

    private static final String ESTADO_INICIAL = "operativa";

    private final TuberiaRepository tuberias;

    public TuberiaService(TuberiaRepository tuberias) {
        this.tuberias = tuberias;
    }

    public List<Tuberia> obtenerTodas() {
        return tuberias.listar();
    }

    public List<Tuberia> obtenerPorRed(Long idRed) {
        return tuberias.listarPorRed(idRed);
    }

    /** 404 si la tubería no existe. */
    public Tuberia obtener(Long id) {
        return tuberias.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la tubería con id " + id));
    }

    /** Registra la tubería con estado "operativa" si no se manda. 400 si un dato no es válido y 409 si el código se repite. */
    public Tuberia crear(Tuberia datos) {
        Tuberia nueva = validar(datos, null);
        if (nueva.getEstado() == null) {
            nueva.setEstado(ESTADO_INICIAL);
        }
        return tuberias.crear(nueva);
    }

    /** Cambia los datos de la tubería. 404 si no existe, 400 si un dato no es válido y 409 si el código es de otra. */
    public Tuberia actualizar(Long id, Tuberia datos) {
        Tuberia actual = obtener(id);
        Tuberia cambios = validar(datos, id);
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        tuberias.actualizar(id, cambios);
        return obtener(id);
    }

    /** Borra la tubería. 404 si no existe y 409 si tiene reportes o mantenimientos. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            tuberias.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la tubería: tiene reportes o mantenimientos relacionados");
        }
    }

    private Tuberia validar(Tuberia d, Long idActual) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getIdRed() == null || !tuberias.existeRed(d.getIdRed())) {
            throw error("La red seleccionada no existe");
        }
        if (estaVacio(d.getCodigoTuberia()) || d.getCodigoTuberia().trim().length() > 50) {
            throw error("codigoTuberia es obligatorio y tiene máximo 50 caracteres");
        }
        if (d.getMaterial() != null && d.getMaterial().trim().length() > 50) {
            throw error("material tiene máximo 50 caracteres");
        }
        if (d.getDiametro() != null && d.getDiametro() <= 0) {
            throw error("diametro debe ser mayor que 0");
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
        if (d.getUbicacion() != null && d.getUbicacion().trim().length() > 255) {
            throw error("ubicacion tiene máximo 255 caracteres");
        }
        String codigo = d.getCodigoTuberia().trim();
        if (tuberias.existeCodigo(codigo, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una tubería con el código " + codigo);
        }
        return new Tuberia(null, d.getIdRed(), null, codigo, limpiar(d.getMaterial()), d.getDiametro(),
                d.getLongitudMetros(), d.getFechaInstalacion(), limpiar(d.getEstado()), limpiar(d.getUbicacion()));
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
