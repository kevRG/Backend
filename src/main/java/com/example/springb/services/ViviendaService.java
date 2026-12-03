package com.example.springb.services;

import com.example.springb.models.Vivienda;
import com.example.springb.repositories.ViviendaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Reglas de las viviendas (tabla viviendas de Neon). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class ViviendaService {

    /** Mismos valores que usa el front (catálogo tipos_vivienda). */
    private static final List<String> TIPOS = List.of("Casa", "Departamento");

    private final ViviendaRepository viviendas;

    public ViviendaService(ViviendaRepository viviendas) {
        this.viviendas = viviendas;
    }

    public List<Vivienda> obtenerTodas() {
        return viviendas.listar();
    }

    public List<Vivienda> obtenerPorCiudadano(Long idCiudadano) {
        return viviendas.listarPorCiudadano(idCiudadano);
    }

    /** 404 si la vivienda no existe. */
    public Vivienda obtener(Long id) {
        return viviendas.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la vivienda con id " + id));
    }

    /** Registra la vivienda. 400 si un dato no es válido y 409 si la dirección ya está registrada. */
    public Vivienda crear(Vivienda datos) {
        Vivienda nueva = validar(datos, null);
        return viviendas.crear(nueva);
    }

    /** Cambia los datos de la vivienda. 404 si no existe, 400 si un dato no es válido y 409 si la dirección es de otra. */
    public Vivienda actualizar(Long id, Vivienda datos) {
        obtener(id);
        Vivienda cambios = validar(datos, id);
        viviendas.actualizar(id, cambios);
        return obtener(id);
    }

    /** Valida y limpia los datos; idActual es la vivienda que se edita (null al crear). */
    private Vivienda validar(Vivienda d, Long idActual) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getIdColonia() == null || !viviendas.existeColonia(d.getIdColonia())) {
            throw error("La colonia seleccionada no existe");
        }
        if (d.getIdCiudadano() != null && !viviendas.existeCiudadano(d.getIdCiudadano())) {
            throw error("El ciudadano seleccionado no existe");
        }
        if (estaVacio(d.getCalle()) || d.getCalle().trim().length() > 150) {
            throw error("calle es obligatoria y tiene máximo 150 caracteres");
        }
        if (estaVacio(d.getNumeroExterior()) || d.getNumeroExterior().trim().length() > 20) {
            throw error("numeroExterior es obligatorio y tiene máximo 20 caracteres");
        }
        if (d.getNumeroInterior() != null && d.getNumeroInterior().trim().length() > 20) {
            throw error("numeroInterior tiene máximo 20 caracteres");
        }
        if (d.getReferencia() != null && d.getReferencia().trim().length() > 255) {
            throw error("referencia tiene máximo 255 caracteres");
        }
        if (d.getNumeroHabitantes() == null || d.getNumeroHabitantes() < 1) {
            throw error("numeroHabitantes debe ser un entero mayor o igual a 1");
        }
        if (d.getTipoVivienda() == null || !TIPOS.contains(d.getTipoVivienda().trim())) {
            throw error("tipoVivienda debe ser Casa o Departamento");
        }
        String calle = d.getCalle().trim();
        String exterior = d.getNumeroExterior().trim();
        String interior = limpiar(d.getNumeroInterior());
        if (viviendas.existeDireccion(d.getIdColonia(), calle, exterior, interior, idActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una vivienda registrada con esa dirección en la colonia");
        }
        return new Vivienda(null, d.getIdColonia(), null, d.getIdCiudadano(), calle, exterior, interior,
                limpiar(d.getReferencia()), d.getNumeroHabitantes(), d.getTipoVivienda().trim());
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
