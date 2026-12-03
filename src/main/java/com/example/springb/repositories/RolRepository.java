package com.example.springb.repositories;

import com.example.springb.models.Rol;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Consultas de la tabla roles (la misma que usa la autenticación). */
@Repository
public class RolRepository {

    private final JdbcTemplate jdbc;

    public RolRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Rol> MAPPER = (rs, fila) -> new Rol(
            rs.getLong("id_rol"),
            rs.getString("nombre_rol"),
            rs.getString("descripcion"),
            rs.getString("estado"));

    private static final String SELECT = "SELECT id_rol, nombre_rol, descripcion, estado FROM roles";

    public List<Rol> listar() {
        return jdbc.query(SELECT + " ORDER BY id_rol", MAPPER);
    }

    public Optional<Rol> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_rol = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otro rol (distinto de idExcluido) ya usa ese nombre. idExcluido puede ser null. */
    public boolean existeNombre(String nombre, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM roles WHERE LOWER(nombre_rol) = LOWER(?) AND id_rol <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, nombre, idExcluido) > 0;
    }

    public Rol crear(String nombre, String descripcion) {
        String sql = """
                INSERT INTO roles (nombre_rol, descripcion, estado)
                VALUES (?, ?, 'activo')
                RETURNING id_rol
                """;
        Long id = jdbc.queryForObject(sql, Long.class, nombre, descripcion);
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si el rol no existe). */
    public int actualizar(Long id, String nombre, String descripcion) {
        String sql = "UPDATE roles SET nombre_rol = ?, descripcion = ? WHERE id_rol = ?";
        return jdbc.update(sql, nombre, descripcion, id);
    }

    /** Regresa cuántas filas borró (0 si el rol no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM roles WHERE id_rol = ?", id);
    }
}