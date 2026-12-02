package com.example.springb.services;

import com.example.springb.dto.CreateColoniaRequest;
import com.example.springb.models.Colonia;
import com.example.springb.repositories.ColoniaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

/**
 * Reglas de las colonias. Los datos se guardan en la tabla colonias de Neon (ColoniaRepository).
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class ColoniaService {

    private final ColoniaRepository colonias;

    public ColoniaService(ColoniaRepository colonias) {
        this.colonias = colonias;
    }

    public List<Colonia> obtenerTodas() {
        return colonias.listar();
    }

    public Optional<Colonia> obtenerPorId(Long id) {
        return colonias.buscarPorId(id);
    }

    /** Igual que obtenerPorId, pero responde 404 si la colonia no existe. */
    public Colonia obtener(Long id) {
        return colonias.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la colonia con id " + id));
    }

    public boolean existe(Long id) {
        return colonias.buscarPorId(id).isPresent();
    }

    /** Registra la colonia con estado "activa". 400 si un dato no es válido y 409 si el nombre ya existe. */
    public Colonia crear(CreateColoniaRequest request) {
        validar(request);
        String nombre = request.getNombreColonia().trim();
        if (colonias.existeNombre(nombre, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe la colonia " + nombre);
        }
        return colonias.crear(nombre, request.getCodigoPostal().trim(), limpiar(request.getDescripcion()),
                request.getLatitud(), request.getLongitud());
    }

    /** Cambia los datos de la colonia. 404 si no existe, 400 si un dato no es válido y 409 si el nombre ya existe. */
    public Colonia actualizar(Long id, CreateColoniaRequest request) {
        obtener(id);
        validar(request);
        String nombre = request.getNombreColonia().trim();
        if (colonias.existeNombre(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe la colonia " + nombre);
        }
        colonias.actualizar(id, nombre, request.getCodigoPostal().trim(), limpiar(request.getDescripcion()),
                request.getLatitud(), request.getLongitud());
        return obtener(id);
    }

    /** Borra la colonia. 404 si no existe y 409 si tiene viviendas, depósitos o redes que dependen de ella. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            colonias.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la colonia: tiene viviendas, depósitos o redes relacionadas");
        }
    }

    /** El municipio no se guarda en colonias: sale del código postal, que debe existir en la tabla codigo_postal. */
    private void validar(CreateColoniaRequest request) {
        if (request == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(request.getNombreColonia()) || request.getNombreColonia().trim().length() > 100) {
            throw error("nombreColonia es obligatorio y tiene máximo 100 caracteres");
        }
        if (request.getCodigoPostal() == null || !request.getCodigoPostal().trim().matches("\\d{5}")) {
            throw error("codigoPostal debe tener 5 dígitos");
        }
        if (!colonias.existeCodigoPostal(request.getCodigoPostal().trim())) {
            throw error("El código postal " + request.getCodigoPostal().trim() + " no está registrado");
        }
        if (request.getDescripcion() != null && request.getDescripcion().length() > 255) {
            throw error("descripcion tiene máximo 255 caracteres");
        }
        if (request.getLatitud() == null || request.getLatitud() < -90 || request.getLatitud() > 90) {
            throw error("latitud es obligatoria y debe estar entre -90 y 90");
        }
        if (request.getLongitud() == null || request.getLongitud() < -180 || request.getLongitud() > 180) {
            throw error("longitud es obligatoria y debe estar entre -180 y 180");
        }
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