package com.example.springb.repositories;

import com.example.springb.models.CodigoPostal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla codigo_postal con el nombre de su municipio (LEFT JOIN a municipios).
 * La llave es el propio código postal (5 caracteres).
 */
@Repository
public class CodigoPostalRepository {

    private final JdbcTemplate jdbc;

    public CodigoPostalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<CodigoPostal> MAPPER = (rs, fila) -> new CodigoPostal(
            rs.getString("codigo_postal"),
            largoONull(rs, "id_municipio"),
            rs.getString("nombre_municipio"));

    private static final String SELECT = """
            SELECT cp.codigo_postal, cp.id_municipio, m.nombre_municipio
            FROM codigo_postal cp
            LEFT JOIN municipios m ON m.id_municipio = cp.id_municipio
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<CodigoPostal> listar() {
        return jdbc.query(SELECT + " ORDER BY cp.codigo_postal", MAPPER);
    }

    public List<CodigoPostal> listarPorMunicipio(Long idMunicipio) {
        return jdbc.query(SELECT + " WHERE cp.id_municipio = ? ORDER BY cp.codigo_postal", MAPPER, idMunicipio);
    }

    public Optional<CodigoPostal> buscar(String codigoPostal) {
        return jdbc.query(SELECT + " WHERE cp.codigo_postal = ?", MAPPER, codigoPostal).stream().findFirst();
    }

    public boolean existeMunicipio(Long idMunicipio) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM municipios WHERE id_municipio = ?", Integer.class, idMunicipio) > 0;
    }

    public CodigoPostal crear(String codigoPostal, Long idMunicipio) {
        jdbc.update("INSERT INTO codigo_postal (codigo_postal, id_municipio) VALUES (?, ?)", codigoPostal, idMunicipio);
        return buscar(codigoPostal).orElseThrow();
    }

    /** Cambia el municipio del código postal. Regresa cuántas filas cambió. */
    public int actualizar(String codigoPostal, Long idMunicipio) {
        return jdbc.update("UPDATE codigo_postal SET id_municipio = ? WHERE codigo_postal = ?", idMunicipio, codigoPostal);
    }

    /** Regresa cuántas filas borró (0 si el código no existe). */
    public int eliminar(String codigoPostal) {
        return jdbc.update("DELETE FROM codigo_postal WHERE codigo_postal = ?", codigoPostal);
    }
}
