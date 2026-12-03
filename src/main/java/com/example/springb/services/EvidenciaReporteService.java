package com.example.springb.services;

import com.example.springb.models.EvidenciaReporte;
import com.example.springb.repositories.EvidenciaReporteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Fotografías de los reportes (tabla evidencias_reporte de Neon), hasta 3 por reporte como en el
 * front. urlFotografia puede ser una URL o la imagen en base64 (data URL) que arma el formulario.
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class EvidenciaReporteService {

    public static final int MAX_POR_REPORTE = 3;
    /** Cabe una foto JPEG reducida en base64; la columna debe ser TEXT para guardarla (sql/evidencias.sql). */
    private static final int MAX_URL = 1_500_000;

    private final EvidenciaReporteRepository evidencias;

    public EvidenciaReporteService(EvidenciaReporteRepository evidencias) {
        this.evidencias = evidencias;
    }

    public List<EvidenciaReporte> obtenerTodas() {
        return evidencias.listar();
    }

    /** 404 si el reporte no existe. */
    public List<EvidenciaReporte> obtenerPorReporte(Long idReporte) {
        validarReporte(idReporte);
        return evidencias.listarPorReporte(idReporte);
    }

    /** 404 si la evidencia no existe. */
    public EvidenciaReporte obtener(Long id) {
        return evidencias.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la evidencia con id " + id));
    }

    /** Agrega una foto al reporte. 404 si el reporte no existe, 400 si un dato no es válido y 409 si ya tiene 3. */
    @Transactional
    public EvidenciaReporte crear(Long idReporte, EvidenciaReporte datos) {
        validarReporte(idReporte);
        EvidenciaReporte limpia = validar(datos);
        if (evidencias.contarPorReporte(idReporte) >= MAX_POR_REPORTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cada reporte admite hasta " + MAX_POR_REPORTE + " fotografías");
        }
        try {
            return evidencias.crear(idReporte, limpia.getUrlFotografia(), limpia.getDescripcion());
        } catch (DataIntegrityViolationException e) {
            throw fotoMuyGrande();
        }
    }

    /** Cambia la foto o su descripción. 404 si no existe y 400 si un dato no es válido. */
    public EvidenciaReporte actualizar(Long id, EvidenciaReporte datos) {
        obtener(id);
        EvidenciaReporte limpia = validar(datos);
        try {
            evidencias.actualizar(id, limpia.getUrlFotografia(), limpia.getDescripcion());
        } catch (DataIntegrityViolationException e) {
            throw fotoMuyGrande();
        }
        return obtener(id);
    }

    /** 404 si no existe. */
    public void eliminar(Long id) {
        obtener(id);
        evidencias.eliminar(id);
    }

    private void validarReporte(Long idReporte) {
        if (idReporte == null || !evidencias.existeReporte(idReporte)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el reporte con id " + idReporte);
        }
    }

    private EvidenciaReporte validar(EvidenciaReporte d) {
        if (d == null || d.getUrlFotografia() == null || d.getUrlFotografia().isBlank()) {
            throw error("urlFotografia es obligatoria");
        }
        String url = d.getUrlFotografia().trim();
        if (url.length() > MAX_URL) {
            throw fotoMuyGrande();
        }
        if (d.getDescripcion() != null && d.getDescripcion().trim().length() > 255) {
            throw error("descripcion tiene máximo 255 caracteres");
        }
        String descripcion = d.getDescripcion() == null || d.getDescripcion().isBlank() ? null : d.getDescripcion().trim();
        return new EvidenciaReporte(null, null, url, descripcion, null);
    }

    private ResponseStatusException fotoMuyGrande() {
        return error("La fotografía es demasiado grande. Usa una imagen más pequeña");
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
