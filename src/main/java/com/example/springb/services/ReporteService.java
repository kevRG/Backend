package com.example.springb.services;

import com.example.springb.dto.CreateReporteRequest;
import com.example.springb.models.Reporte;
import com.example.springb.repositories.ReporteRepository;
import com.example.springb.structures.Cola;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de los reportes. Los datos se guardan en la tabla reportes de Neon (ReporteRepository).
 * Los reportes "Sin asignar" se atienden en orden de llegada con una Cola propia que se arma
 * con lo que hay en la base. Los errores se lanzan como ResponseStatusException para que
 * respondan { "message": "..." }.
 */
@Service
public class ReporteService {

    public static final String SIN_ASIGNAR = "Sin asignar";
    public static final String EN_PROCESO = "En proceso";
    /** Mismos valores que usa el front (catálogos de prioridades y estados de reporte). */
    private static final List<String> PRIORIDADES = List.of("Crítica", "Alta", "Media", "Baja");
    private static final List<String> ESTADOS = List.of(SIN_ASIGNAR, "Diagnóstico", "Programado", EN_PROCESO, "Cerrado");

    private final ReporteRepository reportes;

    public ReporteService(ReporteRepository reportes) {
        this.reportes = reportes;
    }

    public List<Reporte> obtenerTodos() {
        return reportes.listar();
    }

    public Optional<Reporte> obtenerPorId(Long id) {
        return reportes.buscarPorId(id);
    }

    /** Igual que obtenerPorId, pero responde 404 si el reporte no existe. */
    public Reporte obtener(Long id) {
        return reportes.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el reporte con id " + id));
    }

    /** Cola de reportes sin asignar, del primero al último en llegar. */
    public List<Reporte> obtenerPendientes() {
        return armarCola().toList();
    }

    /**
     * Levanta el reporte con la fecha y hora actuales y estado "Sin asignar", así entra a la cola.
     * 400 si un dato no es válido.
     */
    @Transactional
    public Reporte crear(CreateReporteRequest request) {
        Reporte nuevo = armar(request);
        nuevo.setFechaReporte(LocalDate.now());
        nuevo.setHoraReporte(LocalTime.now().truncatedTo(ChronoUnit.SECONDS));
        nuevo.setEstado(SIN_ASIGNAR);
        return reportes.crear(nuevo);
    }

    /** Cambia los datos del reporte conservando fecha, hora y estado. 404 si no existe y 400 si un dato no es válido. */
    public Reporte actualizar(Long id, CreateReporteRequest request) {
        Reporte actual = obtener(id);
        Reporte cambios = armar(request);
        cambios.setEstado(actual.getEstado());
        reportes.actualizar(id, cambios);
        return obtener(id);
    }

    /**
     * Cambia estado y/o prioridad (el que venga en null se conserva). Si el reporte deja de estar
     * "Sin asignar" sale de la cola. 404 si no existe y 400 si un valor no es válido.
     */
    public Reporte cambiarEstado(Long id, String estado, String nivelPrioridad) {
        Reporte actual = obtener(id);
        if (estaVacio(estado) && estaVacio(nivelPrioridad)) {
            throw error("Manda estado, nivelPrioridad o los dos");
        }
        String nuevoEstado = estaVacio(estado) ? actual.getEstado() : estado.trim();
        String nuevaPrioridad = estaVacio(nivelPrioridad) ? actual.getNivelPrioridad() : nivelPrioridad.trim();
        if (!ESTADOS.contains(nuevoEstado)) {
            throw error("estado debe ser uno de: " + String.join(", ", ESTADOS));
        }
        if (!PRIORIDADES.contains(nuevaPrioridad)) {
            throw error("nivelPrioridad debe ser Crítica, Alta, Media o Baja");
        }
        reportes.cambiarEstado(id, nuevoEstado, nuevaPrioridad);
        return obtener(id);
    }

    /**
     * Saca de la cola el reporte que lleva más tiempo esperando y lo marca "En proceso".
     * Si otro usuario lo tomó al mismo tiempo, pasa al siguiente de la cola.
     * Regresa Optional vacío si no hay reportes pendientes.
     */
    @Transactional
    public Optional<Reporte> atenderSiguiente() {
        Cola<Reporte> pendientes = armarCola();
        while (!pendientes.estaVacia()) {
            Reporte reporte = pendientes.desencolar();
            if (reportes.cambiarEstadoSi(reporte.getIdReporte(), SIN_ASIGNAR, EN_PROCESO) == 1) {
                reporte.setEstado(EN_PROCESO);
                return Optional.of(reporte);
            }
        }
        return Optional.empty();
    }

    /** Borra el reporte y sus fotografías. 404 si no existe y 409 si tiene asignaciones o notificaciones. */
    @Transactional
    public void eliminar(Long id) {
        obtener(id);
        try {
            reportes.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el reporte: tiene técnicos asignados o notificaciones");
        }
    }

    /** Arma la cola con los reportes "Sin asignar" de la base, del más antiguo al más reciente. */
    private Cola<Reporte> armarCola() {
        Cola<Reporte> cola = new Cola<>();
        for (Reporte reporte : reportes.listarPorEstado(SIN_ASIGNAR)) {
            cola.encolar(reporte);
        }
        return cola;
    }

    /**
     * Valida los datos y arma el reporte (sin id, fecha, hora ni estado). Si no se manda idVivienda
     * se usa la primera vivienda registrada del ciudadano.
     */
    private Reporte armar(CreateReporteRequest request) {
        if (request == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (request.getIdCiudadano() == null) {
            throw error("idCiudadano es obligatorio");
        }
        if (request.getIdCategoria() == null) {
            throw error("idCategoria es obligatorio");
        }
        if (estaVacio(request.getTitulo()) || request.getTitulo().trim().length() > 150) {
            throw error("titulo es obligatorio y tiene máximo 150 caracteres");
        }
        if (estaVacio(request.getDescripcion())) {
            throw error("descripcion es obligatoria");
        }
        if (estaVacio(request.getUbicacion()) || request.getUbicacion().trim().length() > 255) {
            throw error("ubicacion es obligatoria y tiene máximo 255 caracteres");
        }
        if (request.getFotografia() != null && request.getFotografia().trim().length() > 255) {
            throw error("fotografia tiene máximo 255 caracteres");
        }
        if (request.getNivelPrioridad() == null || !PRIORIDADES.contains(request.getNivelPrioridad().trim())) {
            throw error("nivelPrioridad debe ser Crítica, Alta, Media o Baja");
        }

        Long idCiudadano = request.getIdCiudadano();
        if (!reportes.existeCiudadano(idCiudadano)) {
            throw error("No existe el ciudadano con id " + idCiudadano);
        }
        if (!reportes.existeCategoria(request.getIdCategoria())) {
            throw error("No existe la categoría con id " + request.getIdCategoria());
        }
        if (request.getIdTuberia() != null && !reportes.existeTuberia(request.getIdTuberia())) {
            throw error("No existe la tubería con id " + request.getIdTuberia());
        }
        Long idVivienda = request.getIdVivienda();
        if (idVivienda == null) {
            idVivienda = reportes.primeraVivienda(idCiudadano).orElseThrow(() ->
                    error("El ciudadano " + idCiudadano + " no tiene una vivienda registrada"));
        } else if (!reportes.viviendaEsDeCiudadano(idVivienda, idCiudadano)) {
            throw error("La vivienda " + idVivienda + " no pertenece al ciudadano " + idCiudadano);
        }

        return new Reporte(null, idCiudadano, request.getIdCategoria(), idVivienda, request.getIdTuberia(),
                request.getTitulo().trim(), request.getDescripcion().trim(), null, null,
                request.getUbicacion().trim(), limpiar(request.getFotografia()),
                request.getNivelPrioridad().trim(), null);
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