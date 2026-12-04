package com.example.springb.repositories;

import com.example.springb.models.Colonia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla colonias. El municipio no es una columna de colonias:
 * se obtiene con JOIN colonias → codigo_postal → municipios.
 */
@Repository
public class ColoniaRepository {

    private final JdbcTemplate jdbc;

    public ColoniaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Colonia> MAPPER = (rs, fila) -> new Colonia(
            rs.getLong("id_colonia"),
            rs.getString("nombre_colonia"),
            rs.getString("nombre_municipio"),
            rs.getString("codigo_postal"),
            rs.getString("descripcion"),
            aDouble(rs.getBigDecimal("latitud")),
            aDouble(rs.getBigDecimal("longitud")),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT c.id_colonia, c.nombre_colonia, m.nombre_municipio, c.codigo_postal,
                   c.descripcion, c.latitud, c.longitud, c.estado
            FROM colonias c
            LEFT JOIN codigo_postal cp ON cp.codigo_postal = c.codigo_postal
            LEFT JOIN municipios m ON m.id_municipio = cp.id_municipio
            """;

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<Colonia> listar() {
        return jdbc.query(SELECT + " ORDER BY c.id_colonia", MAPPER);
    }

    public Optional<Colonia> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE c.id_colonia = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otra colonia (distinta de idExcluido) ya usa ese nombre. idExcluido puede ser null. */
    public boolean existeNombre(String nombre, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM colonias WHERE LOWER(nombre_colonia) = LOWER(?) AND id_colonia <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, nombre, idExcluido) > 0;
    }

    public boolean existeCodigoPostal(String codigoPostal) {
        String sql = "SELECT COUNT(*) FROM codigo_postal WHERE codigo_postal = ?";
        return jdbc.queryForObject(sql, Integer.class, codigoPostal) > 0;
    }

    public Colonia crear(String nombre, String codigoPostal, String descripcion, Double latitud, Double longitud) {
        String sql = """
                INSERT INTO colonias (codigo_postal, nombre_colonia, descripcion, latitud, longitud, estado)
                VALUES (?, ?, ?, ?, ?, 'activa')
                RETURNING id_colonia
                """;
        Long id = jdbc.queryForObject(sql, Long.class, codigoPostal, nombre, descripcion, latitud, longitud);
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la colonia no existe). */
    public int actualizar(Long id, String nombre, String codigoPostal, String descripcion, Double latitud, Double longitud) {
        String sql = """
                UPDATE colonias
                SET codigo_postal = ?, nombre_colonia = ?, descripcion = ?, latitud = ?, longitud = ?
                WHERE id_colonia = ?
                """;
        return jdbc.update(sql, codigoPostal, nombre, descripcion, latitud, longitud, id);
    }

    /** Regresa cuántas filas borró (0 si la colonia no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM colonias WHERE id_colonia = ?", id);
    }
}