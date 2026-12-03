package com.example.springb.services;

import com.example.springb.models.Municipio;
import com.example.springb.repositories.MunicipioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Catálogo de municipios (tabla municipios de Neon). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class MunicipioService {

    private final MunicipioRepository municipios;

    public MunicipioService(MunicipioRepository municipios) {
        this.municipios = municipios;
    }

    public List<Municipio> obtenerTodos() {
        return municipios.listar();
    }

    /** 404 si el municipio no existe. */
    public Municipio obtener(Long id) {
        return municipios.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el municipio con id " + id));
    }

    /** 400 si el nombre no es válido y 409 si ya existe. */
    public Municipio crear(Municipio datos) {
        return municipios.crear(validar(datos, null));
    }

    /** 404 si no existe, 400 si el nombre no es válido y 409 si es de otro municipio. */
    public Municipio actualizar(Long id, Municipio datos) {
        obtener(id);
        municipios.actualizar(id, validar(datos, id));
        return obtener(id);
    }

    /** 404 si no existe y 409 si tiene códigos postales. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            municipios.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el municipio: tiene códigos postales registrados");
        }
    }

    /** Regresa el nombre limpio. */
    private String validar(Municipio d, Long idActual) {
        if (d == null || d.getNombreMunicipio() == null || d.getNombreMunicipio().isBlank()
                || d.getNombreMunicipio().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "nombreMunicipio es obligatorio y tiene máximo 100 caracteres");
        }
        String nombre = d.getNombreMunicipio().trim();
        if (municipios.existeNombre(nombre, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el municipio " + nombre);
        }
        return nombre;
    }
}
