package com.example.springb.services;

import com.example.springb.models.ModeloSensor;
import com.example.springb.repositories.ModeloSensorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Catálogo de modelos de sensor (tabla modelos_sensor de Neon). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class ModeloSensorService {

    private final ModeloSensorRepository modelos;

    public ModeloSensorService(ModeloSensorRepository modelos) {
        this.modelos = modelos;
    }

    public List<ModeloSensor> obtenerTodos() {
        return modelos.listar();
    }

    /** 404 si el modelo no existe. */
    public ModeloSensor obtener(Long id) {
        return modelos.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el modelo de sensor con id " + id));
    }

    /** 400 si un dato no es válido y 409 si ya existe esa marca y modelo. */
    public ModeloSensor crear(ModeloSensor datos) {
        return modelos.crear(validar(datos, null));
    }

    /** 404 si no existe, 400 si un dato no es válido y 409 si esa marca y modelo es de otro registro. */
    public ModeloSensor actualizar(Long id, ModeloSensor datos) {
        obtener(id);
        modelos.actualizar(id, validar(datos, id));
        return obtener(id);
    }

    /** 404 si no existe y 409 si hay sensores de ese modelo. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            modelos.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el modelo: hay sensores instalados de ese modelo");
        }
    }

    private ModeloSensor validar(ModeloSensor d, Long idActual) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(d.getMarca()) || d.getMarca().trim().length() > 50) {
            throw error("marca es obligatoria y tiene máximo 50 caracteres");
        }
        if (estaVacio(d.getModelo()) || d.getModelo().trim().length() > 50) {
            throw error("modelo es obligatorio y tiene máximo 50 caracteres");
        }
        if (d.getTipoSensor() != null && d.getTipoSensor().trim().length() > 50) {
            throw error("tipoSensor tiene máximo 50 caracteres");
        }
        String marca = d.getMarca().trim();
        String modelo = d.getModelo().trim();
        if (modelos.existe(marca, modelo, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el modelo " + marca + " " + modelo);
        }
        String tipo = estaVacio(d.getTipoSensor()) ? null : d.getTipoSensor().trim();
        return new ModeloSensor(null, marca, modelo, tipo);
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
