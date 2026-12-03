package com.example.springb.repositories;

import com.example.springb.models.UsuarioAuth;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Cuentas de la tabla usuarios con el nombre de su rol (JOIN a roles).
 * El nombre que regresa la API (name) es nombre + apellido paterno + apellido materno.
 */
@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<UsuarioAuth> MAPPER = (rs, fila) -> new UsuarioAuth(
            rs.getInt("id_usuario"),
            rs.getString("nombre_completo"),
            rs.getString("correo"),
            rs.getString("contrasena_hash"),
            rs.getString("estado"),
            rs.getString("nombre_rol"));

    private static final String SELECT = """
            SELECT u.id_usuario,
                   CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS nombre_completo,
                   u.correo, u.contrasena_hash, u.estado, r.nombre_rol
            FROM usuarios u
            JOIN roles r ON r.id_rol = u.id_rol
            """;

    public Optional<UsuarioAuth> buscarPorId(int id) {
        return jdbc.query(SELECT + " WHERE u.id_usuario = ?", MAPPER, id).stream().findFirst();
    }

    public Optional<UsuarioAuth> buscarPorCorreo(String correo) {
        return jdbc.query(SELECT + " WHERE LOWER(u.correo) = LOWER(?)", MAPPER, correo).stream().findFirst();
    }

    /** La tabla no tiene UNIQUE en correo, así que se revisa antes de insertar. */
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?)";
        return jdbc.queryForObject(sql, Integer.class, correo) > 0;
    }

    public boolean existeRol(String rol) {
        String sql = "SELECT COUNT(*) FROM roles WHERE nombre_rol = ? AND estado = 'activo'";
        return jdbc.queryForObject(sql, Integer.class, rol) > 0;
    }

    /** La tabla no tiene valores por defecto: fecha_registro y estado se llenan aquí. */
    public UsuarioAuth crear(String nombre, String apellidoPaterno, String apellidoMaterno,
                             String correo, String contrasenaHash, String rol) {
        String sql = """
                INSERT INTO usuarios (id_rol, nombre, apellido_paterno, apellido_materno, correo, contrasena_hash, fecha_registro, estado)
                VALUES ((SELECT id_rol FROM roles WHERE nombre_rol = ?), ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, 'activo')
                RETURNING id_usuario
                """;
        Integer id = jdbc.queryForObject(sql, Integer.class, rol, nombre, apellidoPaterno, apellidoMaterno, correo, contrasenaHash);
        return buscarPorId(id).orElseThrow();
    }
}
