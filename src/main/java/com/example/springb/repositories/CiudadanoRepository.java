package com.example.springb.repositories;

import com.example.springb.models.Ciudadano;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla ciudadanos con los datos de su cuenta (JOIN a usuarios).
 * Las fichas se crean junto con la cuenta (UsuarioRepository.crear), por eso aquí solo se leen.
 */
@Repository
public class CiudadanoRepository {

    private final JdbcTemplate jdbc;

    public CiudadanoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Ciudadano> MAPPER = (rs, fila) -> new Ciudadano(
            rs.getLong("id_ciudadano"),
            largoONull(rs, "id_usuario"),
            rs.getString("nombre_completo"),
            rs.getString("correo"),
            rs.getString("telefono"),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT c.id_ciudadano, c.id_usuario,
                   CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS nombre_completo,
                   u.correo, u.telefono, u.estado
            FROM ciudadanos c
            LEFT JOIN usuarios u ON u.id_usuario = c.id_usuario
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Ciudadano> listar() {
        return jdbc.query(SELECT + " ORDER BY nombre_completo", MAPPER);
    }

    public Optional<Ciudadano> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE c.id_ciudadano = ?", MAPPER, id).stream().findFirst();
    }
}
