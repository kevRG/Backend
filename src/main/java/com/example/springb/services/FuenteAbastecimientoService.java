package com.example.springb.services;

import com.example.springb.models.FuenteAbastecimiento;
import com.example.springb.repositories.FuenteAbastecimientoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Fuentes de abastecimiento (tabla fuentes_abastecimiento de Neon): pozos, manantiales y plantas.
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class FuenteAbastecimientoService {

    private static final String OPERATIVA = "operativa";

    private final FuenteAbastecimientoRepository fuentes;

    public FuenteAbastecimientoService(FuenteAbastecimientoRepository fuentes) {
        this.fuentes = fuentes;
    }

    public List<FuenteAbastecimiento> obtenerTodas() {
        return fuentes.listar();
    }

    /** 404 si la fuente no existe. */
    public FuenteAbastecimiento obtener(Long id) {
        return fuentes.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la fuente con id " + id));
    }

    /** Estado "operativa" si no se manda. 400 si un dato no es válido y 409 si el nombre ya existe. */
    public FuenteAbastecimiento crear(FuenteAbastecimiento datos) {
        FuenteAbastecimiento nueva = validar(datos, null);
        if (nueva.getEstado() == null) {
            nueva.setEstado(OPERATIVA);
        }
        return fuentes.crear(nueva);
    }

    /** Conserva el estado si no se manda. 404 si no existe, 400 si un dato no es válido y 409 si el nombre es de otra. */
    public FuenteAbastecimiento actualizar(Long id, FuenteAbastecimiento datos) {
        FuenteAbastecimiento actual = obtener(id);
        FuenteAbastecimiento cambios = validar(datos, id);
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        fuentes.actualizar(id, cambios);
        return obtener(id);
    }

    /** 404 si no existe y 409 si tiene abastecimientos registrados. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            fuentes.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la fuente: tiene abastecimientos registrados. Mejor cambia su estado");
        }
    }

    private FuenteAbastecimiento validar(FuenteAbastecimiento d, Long idActual) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(d.getNombreFuente()) || d.getNombreFuente().trim().length() > 100) {
            throw error("nombreFuente es obligatorio y tiene máximo 100 caracteres");
        }
        if (largo(d.getTipoFuente()) > 50) {
            throw error("tipoFuente tiene máximo 50 caracteres");
        }
        if (largo(d.getUbicacion()) > 255) {
            throw error("ubicacion tiene máximo 255 caracteres");
        }
        if (d.getCapacidadSuministroLitros() != null && d.getCapacidadSuministroLitros() < 0) {
            throw error("capacidadSuministroLitros no puede ser negativa");
        }
        if (largo(d.getDescripcion()) > 255) {
            throw error("descripcion tiene máximo 255 caracteres");
        }
        if (largo(d.getEstado()) > 20) {
            throw error("estado tiene máximo 20 caracteres");
        }
        String nombre = d.getNombreFuente().trim();
        if (fuentes.existeNombre(nombre, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe la fuente " + nombre);
        }
        return new FuenteAbastecimiento(null, nombre, limpiar(d.getTipoFuente()), limpiar(d.getUbicacion()),
                d.getCapacidadSuministroLitros(), limpiar(d.getDescripcion()), limpiar(d.getEstado()));
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private int largo(String texto) {
        return texto == null ? 0 : texto.trim().length();
    }

    private String limpiar(String texto) {
        return estaVacio(texto) ? null : texto.trim();
    }
}
