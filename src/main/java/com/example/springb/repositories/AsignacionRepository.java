package com.example.springb.repositories;

import com.example.springb.models.Asignacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla asignaciones_tecnico con el nombre del técnico (JOIN a tecnicos y usuarios).
 */
@Repository
public class AsignacionRepository {

    private final JdbcTemplate jdbc;

    public AsignacionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Asignacion> MAPPER = (rs, fila) -> new Asignacion(
            rs.getLong("id_asignacion"),
            largoONull(rs, "id_reporte"),
            largoONull(rs, "id_tecnico"),
            rs.getString("nombre_tecnico"),
            rs.getObject("fecha_asignacion", LocalDateTime.class),
            rs.getObject("fecha_inicio", LocalDateTime.class),
            rs.getObject("fecha_termino", LocalDateTime.class),
            rs.getString("observaciones"),
            rs.getString("estado"),
            rs.getString("resultado_atencion"));

    private static final String SELECT = """
            SELECT a.id_asignacion, a.id_reporte, a.id_tecnico,
                   CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS nombre_tecnico,
                   a.fecha_asignacion, a.fecha_inicio, a.fecha_termino, a.observaciones, a.estado,
                   a.resultado_atencion
            FROM asignaciones_tecnico a
            LEFT JOIN tecnicos t ON t.id_tecnico = a.id_tecnico
            LEFT JOIN usuarios u ON u.id_usuario = t.id_usuario
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Asignacion> listar() {
        return jdbc.query(SELECT + " ORDER BY a.fecha_asignacion DESC, a.id_asignacion DESC", MAPPER);
    }

    public List<Asignacion> listarPorReporte(Long idReporte) {
        return jdbc.query(SELECT + " WHERE a.id_reporte = ? ORDER BY a.fecha_asignacion, a.id_asignacion", MAPPER, idReporte);
    }

    public List<Asignacion> listarPorTecnico(Long idTecnico) {
        return jdbc.query(SELECT + " WHERE a.id_tecnico = ? ORDER BY a.fecha_asignacion DESC, a.id_asignacion DESC", MAPPER, idTecnico);
    }

    public Optional<Asignacion> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE a.id_asignacion = ?", MAPPER, id).stream().findFirst();
    }

    /** true si el técnico ya tiene ese reporte asignado y la asignación no está concluida. */
    public boolean existeActiva(Long idReporte, Long idTecnico, String estadoConcluida) {
        String sql = """
                SELECT COUNT(*) FROM asignaciones_tecnico
                WHERE id_reporte = ? AND id_tecnico = ? AND COALESCE(estado, '') <> ?
                """;
        return jdbc.queryForObject(sql, Integer.class, idReporte, idTecnico, estadoConcluida) > 0;
    }

    public Asignacion crear(Long idReporte, Long idTecnico, String observaciones, String estado) {
        String sql = """
                INSERT INTO asignaciones_tecnico (id_reporte, id_tecnico, fecha_asignacion, observaciones, estado)
                VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?)
                RETURNING id_asignacion
                """;
        Long id = jdbc.queryForObject(sql, Long.class, idReporte, idTecnico, observaciones, estado);
        return buscarPorId(id).orElseThrow();
    }
}
