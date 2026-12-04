package com.example.springb.repositories;

import com.example.springb.models.Tecnico;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla tecnicos. Los datos de la persona salen de usuarios y la especialidad
 * de especialidades (JOIN).
 */
@Repository
public class TecnicoRepository {

    private final JdbcTemplate jdbc;

    public TecnicoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Tecnico> MAPPER = (rs, fila) -> new Tecnico(
            rs.getLong("id_tecnico"),
            largoONull(rs, "id_usuario"),
            largoONull(rs, "id_especialidad"),
            rs.getString("nombre"),
            rs.getString("apellidos"),
            rs.getString("telefono"),
            rs.getString("correo"),
            rs.getString("especialidad"),
            rs.getObject("fecha_contratacion", LocalDate.class),
            rs.getString("disponibilidad"));

    private static final String SELECT = """
            SELECT t.id_tecnico, t.id_usuario, t.id_especialidad, u.nombre,
                   CONCAT_WS(' ', u.apellido_paterno, u.apellido_materno) AS apellidos,
                   u.telefono, u.correo, e.especialidad, t.fecha_contratacion, t.disponibilidad
            FROM tecnicos t
            LEFT JOIN usuarios u ON u.id_usuario = t.id_usuario
            LEFT JOIN especialidades e ON e.id_especialidad = t.id_especialidad
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Tecnico> listar() {
        return jdbc.query(SELECT + " ORDER BY t.id_tecnico", MAPPER);
    }

    public Optional<Tecnico> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE t.id_tecnico = ?", MAPPER, id).stream().findFirst();
    }

    /** id de la cuenta de usuarios con ese correo, si existe y tiene el rol indicado. */
    public Optional<Long> buscarIdUsuario(String correo, String rol) {
        String sql = """
                SELECT u.id_usuario FROM usuarios u
                JOIN roles r ON r.id_rol = u.id_rol
                WHERE LOWER(u.correo) = LOWER(?) AND r.nombre_rol = ?
                """;
        return jdbc.queryForList(sql, Long.class, correo, rol).stream().findFirst();
    }

    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?)";
        return jdbc.queryForObject(sql, Integer.class, correo) > 0;
    }

    public boolean existeTecnicoDeUsuario(Long idUsuario) {
        String sql = "SELECT COUNT(*) FROM tecnicos WHERE id_usuario = ?";
        return jdbc.queryForObject(sql, Integer.class, idUsuario) > 0;
    }

    /** id de la especialidad con ese nombre; si no existe, la registra en el catálogo especialidades. */
    public Long buscarOCrearEspecialidad(String especialidad) {
        String buscar = "SELECT id_especialidad FROM especialidades WHERE LOWER(especialidad) = LOWER(?) ORDER BY id_especialidad";
        Optional<Long> existente = jdbc.queryForList(buscar, Long.class, especialidad).stream().findFirst();
        if (existente.isPresent()) {
            return existente.get();
        }
        String insertar = "INSERT INTO especialidades (especialidad) VALUES (?) RETURNING id_especialidad";
        return jdbc.queryForObject(insertar, Long.class, especialidad);
    }

    public Tecnico crear(Long idUsuario, Long idEspecialidad, LocalDate fechaContratacion, String disponibilidad) {
        String sql = """
                INSERT INTO tecnicos (id_usuario, id_especialidad, fecha_contratacion, disponibilidad)
                VALUES (?, ?, ?, ?)
                RETURNING id_tecnico
                """;
        Long id = jdbc.queryForObject(sql, Long.class, idUsuario, idEspecialidad, fechaContratacion, disponibilidad);
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si el técnico no existe). La cuenta de usuario no se cambia. */
    public int actualizar(Long id, Long idEspecialidad, LocalDate fechaContratacion, String disponibilidad) {
        String sql = """
                UPDATE tecnicos SET id_especialidad = ?, fecha_contratacion = ?, disponibilidad = ?
                WHERE id_tecnico = ?
                """;
        return jdbc.update(sql, idEspecialidad, fechaContratacion, disponibilidad, id);
    }

    /** Regresa cuántas filas borró (0 si el técnico no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM tecnicos WHERE id_tecnico = ?", id);
    }
}