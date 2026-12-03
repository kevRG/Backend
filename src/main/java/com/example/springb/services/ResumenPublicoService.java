package com.example.springb.services;

import com.example.springb.models.ResumenPublico;
import com.example.springb.models.SuministroColonia;
import com.example.springb.repositories.ResumenPublicoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos de la portada pública (index.html), que se ve sin iniciar sesión: por eso sus rutas
 * van en /api/publico/** y no piden token. Solo regresa totales, ningún dato personal.
 */
@Service
public class ResumenPublicoService {

    /** Mismo umbral que el front (UMBRAL_CRITICO en utils.js): debajo de 20 % un depósito es crítico. */
    public static final int UMBRAL_CRITICO = 20;
    private static final int DIAS_PROMEDIO = 7;
    /** Valor de sensores.estado de un sensor conectado (el mismo que usa el front). */
    private static final String SENSOR_EN_LINEA = "en línea";

    private final ResumenPublicoRepository resumen;

    public ResumenPublicoService(ResumenPublicoRepository resumen) {
        this.resumen = resumen;
    }

    /** Litros de hoy y de ayer, promedio diario de los 7 días anteriores, reserva, sensores y cuadrillas. */
    public ResumenPublico obtenerResumen() {
        LocalDate hoy = LocalDate.now();
        double litrosHoy = litrosDelDia(hoy);
        double litrosAyer = litrosDelDia(hoy.minusDays(1));
        double semana = resumen.litrosEntre(hoy.minusDays(DIAS_PROMEDIO).atStartOfDay(), hoy.atStartOfDay());
        return new ResumenPublico(
                litrosHoy,
                litrosAyer,
                semana / DIAS_PROMEDIO,
                resumen.porcentajeDepositosSeguros(UMBRAL_CRITICO).orElse(null),
                resumen.contarSensoresPorEstado(SENSOR_EN_LINEA),
                resumen.contarCuadrillasActivas(),
                resumen.ultimaLectura().orElse(null));
    }

    /** Suministro de cada colonia para la consulta "¿cómo está el agua en mi colonia?". */
    public List<SuministroColonia> obtenerSuministroColonias() {
        return resumen.suministroPorColonia(UMBRAL_CRITICO);
    }

    private double litrosDelDia(LocalDate dia) {
        LocalDateTime inicio = dia.atStartOfDay();
        return resumen.litrosEntre(inicio, inicio.plusDays(1));
    }
}
