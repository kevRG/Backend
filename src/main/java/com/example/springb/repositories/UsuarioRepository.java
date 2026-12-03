package com.example.springb.repositories;

import com.example.springb.models.Usuario;
import com.example.springb.models.UsuarioAuth;
import com.example.springb.security.Roles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Cuentas de la tabla usuarios con el nombre de su rol (JOIN a roles).
 * UsuarioAuth (con el hash de la contraseña) es solo para el login; Usuario (sin contraseña)
 * es lo que regresa /api/usuarios. El nombre completo es nombre + apellido paterno + apellido materno.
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

    private static final RowMapper<Usuario> MAPPER_USUARIO = (rs, fila) -> new Usuario(
            rs.getLong("id_usuario"),
            largoONull(rs, "id_rol"),
            rs.getString("nombre_rol"),
            largoONull(rs, "id_ciudadano"),
            rs.getString("nombre"),
            rs.getString("apellido_paterno"),
            rs.getString("apellido_materno"),
            rs.getString("nombre_completo"),
            rs.getString("correo"),
            rs.getString("telefono"),
            rs.getObject("fecha_registro", LocalDateTime.class),
            rs.getString("estado"));

    /** Sin contrasena_hash: estos datos sí se pueden mandar al front. */
    private static final String SELECT_USUARIO = """
            SELECT u.id_usuario, u.id_rol, r.nombre_rol,
                   (SELECT MIN(c.id_ciudadano) FROM ciudadanos c WHERE c.id_usuario = u.id_usuario) AS id_ciudadano,
                   u.nombre, u.apellido_paterno, u.apellido_materno,
                   CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS nombre_completo,
                   u.correo, u.telefono, u.fecha_registro, u.estado
            FROM usuarios u
            LEFT JOIN roles r ON r.id_rol = u.id_rol
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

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

    /** Igual que existeCorreo, pero sin contar la cuenta idExcluido (para editar). */
    public boolean existeCorreoDeOtro(String correo, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?) AND id_usuario <> ?";
        return jdbc.queryForObject(sql, Integer.class, correo, idExcluido) > 0;
    }

    public boolean existeRol(String rol) {
        String sql = "SELECT COUNT(*) FROM roles WHERE nombre_rol = ? AND estado = 'activo'";
        return jdbc.queryForObject(sql, Integer.class, rol) > 0;
    }

    /** Lo usa el registro público (AuthService): la cuenta se crea sin teléfono. */
    public UsuarioAuth crear(String nombre, String apellidoPaterno, String apellidoMaterno,
                             String correo, String contrasenaHash, String rol) {
        return crear(nombre, apellidoPaterno, apellidoMaterno, correo, contrasenaHash, null, rol);
    }

    /**
     * La tabla no tiene valores por defecto: fecha_registro y estado se llenan aquí.
     * Si el rol es ciudadano, en la misma sentencia se crea su ficha en ciudadanos
     * (la necesita para registrar viviendas y levantar reportes).
     */
    public UsuarioAuth crear(String nombre, String apellidoPaterno, String apellidoMaterno,
                             String correo, String contrasenaHash, String telefono, String rol) {
        String sql = """
                WITH nuevo AS (
                    INSERT INTO usuarios (id_rol, nombre, apellido_paterno, apellido_materno, correo, contrasena_hash,
                                          telefono, fecha_registro, estado)
                    VALUES ((SELECT id_rol FROM roles WHERE nombre_rol = ?), ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, 'activo')
                    RETURNING id_usuario
                ), ficha AS (
                    INSERT INTO ciudadanos (id_usuario)
                    SELECT id_usuario FROM nuevo WHERE ?
                )
                SELECT id_usuario FROM nuevo
                """;
        Integer id = jdbc.queryForObject(sql, Integer.class, rol, nombre, apellidoPaterno, apellidoMaterno,
                correo, contrasenaHash, telefono, Roles.CIUDADANO.equals(rol));
        return buscarPorId(id).orElseThrow();
    }

    public List<Usuario> listar() {
        return jdbc.query(SELECT_USUARIO + " ORDER BY u.id_usuario", MAPPER_USUARIO);
    }

    /** La cuenta sin contraseña, para /api/usuarios. */
    public Optional<Usuario> buscar(Long id) {
        return jdbc.query(SELECT_USUARIO + " WHERE u.id_usuario = ?", MAPPER_USUARIO, id).stream().findFirst();
    }

    /** Cambia los datos de la cuenta (no la contraseña ni el estado). Regresa las filas cambiadas. */
    public int actualizar(Long id, String nombre, String apellidoPaterno, String apellidoMaterno,
                          String correo, String telefono, String rol) {
        String sql = """
                UPDATE usuarios
                SET id_rol = (SELECT id_rol FROM roles WHERE nombre_rol = ?), nombre = ?, apellido_paterno = ?,
                    apellido_materno = ?, correo = ?, telefono = ?
                WHERE id_usuario = ?
                """;
        return jdbc.update(sql, rol, nombre, apellidoPaterno, apellidoMaterno, correo, telefono, id);
    }

    public int actualizarContrasena(Long id, String contrasenaHash) {
        return jdbc.update("UPDATE usuarios SET contrasena_hash = ? WHERE id_usuario = ?", contrasenaHash, id);
    }

    public int cambiarEstado(Long id, String estado) {
        return jdbc.update("UPDATE usuarios SET estado = ? WHERE id_usuario = ?", estado, id);
    }

    /** Crea la ficha en ciudadanos si la cuenta todavía no tiene (por ejemplo, al cambiarla a rol ciudadano). */
    public void asegurarFichaCiudadano(Long id) {
        String sql = """
                INSERT INTO ciudadanos (id_usuario)
                SELECT ? WHERE NOT EXISTS (SELECT 1 FROM ciudadanos WHERE id_usuario = ?)
                """;
        jdbc.update(sql, id, id);
    }

    /** Borra la ficha de ciudadano (si tiene) y luego la cuenta. Regresa las filas borradas de usuarios. */
    public int eliminar(Long id) {
        jdbc.update("DELETE FROM ciudadanos WHERE id_usuario = ?", id);
        return jdbc.update("DELETE FROM usuarios WHERE id_usuario = ?", id);
    }
}