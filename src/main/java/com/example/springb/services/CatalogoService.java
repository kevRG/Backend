package com.example.springb.services;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Listas fijas que usan los formularios del front (antes estaban en datos.js). Los catálogos que
 * viven en tablas (roles, especialidades, categorías, colonias) tienen su propio endpoint.
 */
@Service
public class CatalogoService {

    private static final Map<String, List<String>> CATALOGOS = crear();

    private static Map<String, List<String>> crear() {
        Map<String, List<String>> c = new LinkedHashMap<>();
        c.put("tiposDeposito", List.of("Tanque elevado", "Cisterna subterránea", "Depósito superficial"));
        c.put("estadosDeposito", List.of("operativo", "en mantenimiento", "fuera de servicio"));
        c.put("disponibilidades", List.of("Disponible", "En servicio", "Fuera de turno"));
        c.put("estadosUsuario", List.of("activo", "inactivo"));
        c.put("tiposVivienda", List.of("Casa", "Departamento"));
        c.put("prioridades", List.of("Crítica", "Alta", "Media", "Baja"));
        c.put("gravedades", List.of("Baja", "Media", "Alta"));
        c.put("estadosReporte", List.of("Sin asignar", "Diagnóstico", "Programado", "En proceso", "Cerrado"));
        c.put("estadosAsignacion", List.of("Programada", "En camino", "En sitio", "Concluida"));
        c.put("estadosSensor", List.of("en línea", "sin conexión", "en mantenimiento"));
        return Collections.unmodifiableMap(c);
    }

    /** Todos los catálogos, con llaves en camelCase (por ejemplo "estadosReporte"). */
    public Map<String, List<String>> obtenerTodos() {
        return CATALOGOS;
    }
}
