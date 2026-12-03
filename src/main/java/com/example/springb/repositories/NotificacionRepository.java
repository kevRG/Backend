package com.example.springb.repositories;

import com.example.springb.models.Notificacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla notificaciones. El depósito sale del sensor (LEFT JOIN a sensores y depositos).
 */
@Repository
public class NotificacionRepository {

    private final JdbcTemplate jdbc;

    public NotificacionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Notificacion> MAPPER = (rs, fila) -> new Notificacion(
            rs.getLong("id_notificacion"),
            largoONull(rs, "id_sensor"),
            largoONull(rs, "id_deposito"),
            rs.getString("nombre_deposito"),
            largoONull(rs, "id_reporte"),
            rs.getString("tipo_alerta"),
            rs.getString("mensaje"),
            rs.getObject("fecha_hora", LocalDateTime.class),
            rs.getBoolean("leida"),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT n.id_notificacion, n.id_sensor, s.id_deposito, d.nombre_deposito, n.id_reporte, n.tipo_alerta,
                   n.mensaje, n.fecha_hora, COALESCE(n.leida, FALSE) AS leida, n.estado
            FROM notificaciones n
            LEFT JOIN sensores s ON s.id_sensor = n.id_sensor
            LEFT JOIN depositos d ON d.id_deposito = s.id_deposito
            """;

    private static final String ORDEN = " ORDER BY n.fecha_hora DESC, n.id_notificacion DESC";

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Notificacion> listar() {
        return jdbc.query(SELECT + ORDEN, MAPPER);
    }

    /** Solo las leídas (true) o solo las pendientes (false). */
    public List<Notificacion> listarPorLeida(boolean leida) {
        return jdbc.query(SELECT + " WHERE COALESCE(n.leida, FALSE) = ?" + ORDEN, MAPPER, leida);
    }

    public Optional<Notificacion> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE n.id_notificacion = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeSensor(Long idSensor) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sensores WHERE id_sensor = ?", Integer.class, idSensor) > 0;
    }

    public boolean existeReporte(Long idReporte) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM reportes WHERE id_reporte = ?", Integer.class, idReporte) > 0;
    }

    /** La crea sin leer, con la fecha y hora de la base. */
    public Notificacion crear(Notificacion n) {
        String sql = """
                INSERT INTO notificaciones (id_sensor, id_reporte, tipo_alerta, mensaje, fecha_hora, leida, estado)
                VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, FALSE, ?)
                RETURNING id_notificacion
                """;
        Long id = jdbc.queryForObject(sql, Long.class, n.getIdSensor(), n.getIdReporte(), n.getTipoAlerta(),
                n.getMensaje(), n.getEstado());
        return buscarPorId(id).orElseThrow();
    }

    /** Cambia sensor, reporte, tipo, mensaje y estado (no la fecha ni si está leída). */
    public int actualizar(Long id, Notificacion n) {
        String sql = """
                UPDATE notificaciones
                SET id_sensor = ?, id_reporte = ?, tipo_alerta = ?, mensaje = ?, estado = ?
                WHERE id_notificacion = ?
                """;
        return jdbc.update(sql, n.getIdSensor(), n.getIdReporte(), n.getTipoAlerta(), n.getMensaje(), n.getEstado(), id);
    }

    public int marcarLeida(Long id, boolean leida) {
        return jdbc.update("UPDATE notificaciones SET leida = ? WHERE id_notificacion = ?", leida, id);
    }

    /** Marca como leídas todas las pendientes. Regresa cuántas cambió. */
    public int marcarTodasLeidas() {
        return jdbc.update("UPDATE notificaciones SET leida = TRUE WHERE COALESCE(leida, FALSE) = FALSE");
    }

    /** Regresa cuántas filas borró (0 si no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM notificaciones WHERE id_notificacion = ?", id);
    }
}
