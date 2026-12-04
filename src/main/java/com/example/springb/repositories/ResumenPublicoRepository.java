package com.example.springb.repositories;

import com.example.springb.models.SuministroColonia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Totales para la portada pública. Solo regresa sumas y conteos, nunca datos de personas.
 * Un depósito es "seguro" si su nivel es al menos el porcentaje umbral de su capacidad.
 */
@Repository
public class ResumenPublicoRepository {

    private final JdbcTemplate jdbc;

    public ResumenPublicoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<SuministroColonia> MAPPER_COLONIA = (rs, fila) -> {
        int valor = rs.getInt("porcentaje");
        Integer porcentaje = rs.wasNull() ? null : valor;
        return new SuministroColonia(
                rs.getLong("id_colonia"),
                rs.getString("nombre_colonia"),
                rs.getString("estado"),
                rs.getInt("depositos"),
                rs.getDouble("capacidad_litros"),
                rs.getDouble("nivel_litros"),
                porcentaje,
                rs.getInt("depositos_criticos"));
    };

    /** Litros recibidos en abastecimientos con fecha_hora en [desde, hasta). */
    public double litrosEntre(LocalDateTime desde, LocalDateTime hasta) {
        String sql = "SELECT COALESCE(SUM(litros_recibidos), 0) FROM abastecimientos WHERE fecha_hora >= ? AND fecha_hora < ?";
        return jdbc.queryForObject(sql, Double.class, desde, hasta);
    }

    /** Porcentaje (0 a 100) de depósitos con capacidad cuyo nivel es al menos el umbral. Vacío si no hay depósitos. */
    public Optional<Integer> porcentajeDepositosSeguros(int umbral) {
        String sql = """
                SELECT ROUND(100.0 * COUNT(*) FILTER (WHERE COALESCE(nivel_actual_litros, 0) * 100 >= ? * capacidad_litros)
                             / NULLIF(COUNT(*), 0))
                FROM depositos
                WHERE capacidad_litros > 0
                """;
        return Optional.ofNullable(jdbc.queryForObject(sql, Integer.class, umbral));
    }

    public int contarSensoresPorEstado(String estado) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sensores WHERE estado = ?", Integer.class, estado);
    }

    /** Técnicos distintos con alguna asignación todavía abierta (Programada, En camino o En sitio). */
    public int contarCuadrillasActivas() {
        String sql = """
                SELECT COUNT(DISTINCT id_tecnico) FROM asignaciones_tecnico
                WHERE estado IN ('Programada', 'En camino', 'En sitio')
                """;
        return jdbc.queryForObject(sql, Integer.class);
    }

    public Optional<LocalDateTime> ultimaLectura() {
        return Optional.ofNullable(jdbc.queryForObject("SELECT MAX(fecha_hora) FROM lecturas_sensor", LocalDateTime.class));
    }

    /** Suma de capacidad y nivel de los depósitos de cada colonia, con cuántos están bajo el umbral. */
    public List<SuministroColonia> suministroPorColonia(int umbral) {
        String sql = """
                SELECT c.id_colonia, c.nombre_colonia, c.estado,
                       COUNT(d.id_deposito) AS depositos,
                       COALESCE(SUM(d.capacidad_litros), 0) AS capacidad_litros,
                       COALESCE(SUM(d.nivel_actual_litros), 0) AS nivel_litros,
                       ROUND(100.0 * SUM(d.nivel_actual_litros) / NULLIF(SUM(d.capacidad_litros), 0)) AS porcentaje,
                       COUNT(*) FILTER (WHERE d.capacidad_litros > 0
                                        AND COALESCE(d.nivel_actual_litros, 0) * 100 < ? * d.capacidad_litros) AS depositos_criticos
                FROM colonias c
                LEFT JOIN depositos d ON d.id_colonia = c.id_colonia
                GROUP BY c.id_colonia, c.nombre_colonia, c.estado
                ORDER BY c.nombre_colonia
                """;
        return jdbc.query(sql, MAPPER_COLONIA, umbral);
    }
}
