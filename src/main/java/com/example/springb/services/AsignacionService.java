package com.example.springb.services;

import com.example.springb.models.Asignacion;
import com.example.springb.models.Reporte;
import com.example.springb.repositories.AsignacionRepository;
import com.example.springb.repositories.ReporteRepository;
import com.example.springb.repositories.TecnicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Asignación de técnicos a reportes (tabla asignaciones_tecnico de Neon). Al asignar, un reporte
 * "Sin asignar" pasa a "Programado" y deja la cola de pendientes. Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class AsignacionService {

    public static final String PROGRAMADA = "Programada";
    public static final String CONCLUIDA = "Concluida";
    private static final String REPORTE_CERRADO = "Cerrado";
    private static final String REPORTE_PROGRAMADO = "Programado";

    private final AsignacionRepository asignaciones;
    private final ReporteRepository reportes;
    private final TecnicoRepository tecnicos;

    public AsignacionService(AsignacionRepository asignaciones, ReporteRepository reportes, TecnicoRepository tecnicos) {
        this.asignaciones = asignaciones;
        this.reportes = reportes;
        this.tecnicos = tecnicos;
    }

    public List<Asignacion> obtenerTodas() {
        return asignaciones.listar();
    }

    public List<Asignacion> obtenerPorReporte(Long idReporte) {
        return asignaciones.listarPorReporte(idReporte);
    }

    public List<Asignacion> obtenerPorTecnico(Long idTecnico) {
        return asignaciones.listarPorTecnico(idTecnico);
    }

    /** 404 si la asignación no existe. */
    public Asignacion obtener(Long id) {
        return asignaciones.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la asignación con id " + id));
    }

    /**
     * Asigna el técnico al reporte con estado "Programada". 404 si el reporte no existe, 400 si está
     * cerrado o el técnico no existe y 409 si ese técnico ya lo tiene asignado sin concluir.
     */
    @Transactional
    public Asignacion crear(Long idReporte, Long idTecnico, String observaciones) {
        Reporte reporte = reportes.buscarPorId(idReporte)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el reporte con id " + idReporte));
        if (REPORTE_CERRADO.equals(reporte.getEstado())) {
            throw error("No se puede asignar un técnico a un reporte cerrado");
        }
        if (idTecnico == null || tecnicos.buscarPorId(idTecnico).isEmpty()) {
            throw error("El técnico seleccionado no existe");
        }
        String nota = observaciones == null || observaciones.isBlank() ? null : observaciones.trim();
        if (asignaciones.existeActiva(idReporte, idTecnico, CONCLUIDA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese técnico ya tiene este reporte asignado");
        }
        Asignacion nueva = asignaciones.crear(idReporte, idTecnico, nota, PROGRAMADA);
        reportes.cambiarEstadoSi(idReporte, ReporteService.SIN_ASIGNAR, REPORTE_PROGRAMADO);
        return nueva;
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
