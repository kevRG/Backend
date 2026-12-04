package com.example.springb.repositories;

import com.example.springb.models.LecturaSensor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla lecturas_sensor. idDeposito sale del sensor y porcentaje_llenado se calcula
 * con la capacidad del depósito (JOIN a sensores y depositos).
 */
@Repository
public class LecturaSensorRepository {

    private final JdbcTemplate jdbc;

    public LecturaSensorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<LecturaSensor> MAPPER = (rs, fila) -> new LecturaSensor(
            rs.getLong("id_lectura"),
            largoONull(rs, "id_sensor"),
            largoONull(rs, "id_deposito"),
            rs.getObject("fecha_hora", LocalDateTime.class),
            aDouble(rs.getBigDecimal("nivel_agua_litros")),
            aDouble(rs.getBigDecimal("porcentaje_llenado")),
            aDouble(rs.getBigDecimal("temperatura")),
            rs.getString("observaciones"));

    private static final String SELECT = """
            SELECT l.id_lectura, l.id_sensor, s.id_deposito, l.fecha_hora, l.nivel_agua_litros,
                   CASE WHEN d.capacidad_litros > 0
                        THEN ROUND(l.nivel_agua_litros * 100 / d.capacidad_litros, 2) END AS porcentaje_llenado,
                   l.temperatura, l.observaciones
            FROM lecturas_sensor l
            LEFT JOIN sensores s ON s.id_sensor = l.id_sensor
            LEFT JOIN depositos d ON d.id_deposito = s.id_deposito
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    /** Todas las lecturas, de la más reciente a la más vieja. */
    public List<LecturaSensor> listar() {
        return jdbc.query(SELECT + " ORDER BY l.fecha_hora DESC, l.id_lectura DESC", MAPPER);
    }

    public List<LecturaSensor> listarPorSensor(Long idSensor) {
        return jdbc.query(SELECT + " WHERE l.id_sensor = ? ORDER BY l.fecha_hora DESC, l.id_lectura DESC", MAPPER, idSensor);
    }

    public List<LecturaSensor> listarPorDeposito(Long idDeposito) {
        return jdbc.query(SELECT + " WHERE s.id_deposito = ? ORDER BY l.fecha_hora DESC, l.id_lectura DESC", MAPPER, idDeposito);
    }

    public Optional<LecturaSensor> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE l.id_lectura = ?", MAPPER, id).stream().findFirst();
    }

    /** Capacidad en litros del depósito donde está el sensor (vacío si el sensor no tiene depósito). */
    public Optional<Double> capacidadDelDeposito(Long idSensor) {
        String sql = """
                SELECT d.capacidad_litros FROM sensores s
                JOIN depositos d ON d.id_deposito = s.id_deposito
                WHERE s.id_sensor = ?
                """;
        return jdbc.queryForList(sql, BigDecimal.class, idSensor).stream().findFirst().map(BigDecimal::doubleValue);
    }

    public LecturaSensor crear(LecturaSensor l) {
        String sql = """
                INSERT INTO lecturas_sensor (id_sensor, fecha_hora, nivel_agua_litros, temperatura, observaciones)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_lectura
                """;
        Long id = jdbc.queryForObject(sql, Long.class, l.getIdSensor(), l.getFechaHora(), l.getNivelAguaLitros(),
                l.getTemperatura(), l.getObservaciones());
        return buscarPorId(id).orElseThrow();
    }

    /**
     * Si esta es la lectura de nivel más reciente del depósito del sensor, copia el nivel a
     * depositos.nivel_actual_litros para que la lista de depósitos muestre el nivel actual.
     */
    public int actualizarNivelDeposito(Long idLectura) {
        String sql = """
                UPDATE depositos d
                SET nivel_actual_litros = l.nivel_agua_litros
                FROM lecturas_sensor l
                JOIN sensores s ON s.id_sensor = l.id_sensor
                WHERE l.id_lectura = ?
                  AND d.id_deposito = s.id_deposito
                  AND l.nivel_agua_litros IS NOT NULL
                  AND NOT EXISTS (
                      SELECT 1 FROM lecturas_sensor l2
                      JOIN sensores s2 ON s2.id_sensor = l2.id_sensor
                      WHERE s2.id_deposito = s.id_deposito
                        AND l2.nivel_agua_litros IS NOT NULL
                        AND l2.fecha_hora > l.fecha_hora)
                """;
        return jdbc.update(sql, idLectura);
    }

    /** Regresa cuántas filas cambió (0 si la lectura no existe). El sensor no cambia. */
    public int actualizar(Long id, LecturaSensor l) {
        String sql = """
                UPDATE lecturas_sensor SET fecha_hora = ?, nivel_agua_litros = ?, temperatura = ?, observaciones = ?
                WHERE id_lectura = ?
                """;
        return jdbc.update(sql, l.getFechaHora(), l.getNivelAguaLitros(), l.getTemperatura(), l.getObservaciones(), id);
    }

    /** Regresa cuántas filas borró (0 si la lectura no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM lecturas_sensor WHERE id_lectura = ?", id);
    }
}
