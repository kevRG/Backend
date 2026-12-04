package com.example.springb.repositories;

import com.example.springb.models.Sensor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla sensores con su depósito y su modelo (JOIN a depositos y modelos_sensor).
 */
@Repository
public class SensorRepository {

    private final JdbcTemplate jdbc;

    public SensorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Sensor> MAPPER = (rs, fila) -> new Sensor(
            rs.getLong("id_sensor"),
            largoONull(rs, "id_deposito"),
            rs.getString("nombre_deposito"),
            largoONull(rs, "id_modelo"),
            rs.getString("marca"),
            rs.getString("modelo"),
            rs.getString("tipo_sensor"),
            rs.getObject("fecha_instalacion", LocalDate.class),
            rs.getObject("ultima_conexion", LocalDateTime.class),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT s.id_sensor, s.id_deposito, d.nombre_deposito, s.id_modelo, m.marca, m.modelo, m.tipo_sensor,
                   s.fecha_instalacion, s.ultima_conexion, s.estado
            FROM sensores s
            LEFT JOIN depositos d ON d.id_deposito = s.id_deposito
            LEFT JOIN modelos_sensor m ON m.id_modelo = s.id_modelo
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Sensor> listar() {
        return jdbc.query(SELECT + " ORDER BY s.id_sensor", MAPPER);
    }

    public List<Sensor> listarPorDeposito(Long idDeposito) {
        return jdbc.query(SELECT + " WHERE s.id_deposito = ? ORDER BY s.id_sensor", MAPPER, idDeposito);
    }

    public Optional<Sensor> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE s.id_sensor = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeDeposito(Long idDeposito) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM depositos WHERE id_deposito = ?", Integer.class, idDeposito) > 0;
    }

    public boolean existeModelo(Long idModelo) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM modelos_sensor WHERE id_modelo = ?", Integer.class, idModelo) > 0;
    }

    public Sensor crear(Sensor s) {
        String sql = """
                INSERT INTO sensores (id_deposito, id_modelo, fecha_instalacion, ultima_conexion, estado)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_sensor
                """;
        Long id = jdbc.queryForObject(sql, Long.class, s.getIdDeposito(), s.getIdModelo(), s.getFechaInstalacion(),
                s.getUltimaConexion(), s.getEstado());
        return buscarPorId(id).orElseThrow();
    }

    /** Cambia depósito, modelo, fecha y estado (la última conexión la pone cada lectura). Regresa las filas cambiadas. */
    public int actualizar(Long id, Sensor s) {
        String sql = """
                UPDATE sensores SET id_deposito = ?, id_modelo = ?, fecha_instalacion = ?, estado = ?
                WHERE id_sensor = ?
                """;
        return jdbc.update(sql, s.getIdDeposito(), s.getIdModelo(), s.getFechaInstalacion(), s.getEstado(), id);
    }

    /** Marca el sensor "en línea" y guarda la conexión más reciente (no retrocede si llega una lectura vieja). */
    public int registrarConexion(Long id, LocalDateTime fechaHora, String estadoEnLinea) {
        String sql = """
                UPDATE sensores
                SET ultima_conexion = GREATEST(COALESCE(ultima_conexion, ?), ?), estado = ?
                WHERE id_sensor = ?
                """;
        return jdbc.update(sql, fechaHora, fechaHora, estadoEnLinea, id);
    }

    /** Regresa cuántas filas borró (0 si el sensor no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM sensores WHERE id_sensor = ?", id);
    }
}
