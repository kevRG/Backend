package com.example.springb.repositories;

import com.example.springb.models.CategoriaProblema;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla categorias_problema (solo lectura: el catálogo se llena con sql).
 */
@Repository
public class CategoriaRepository {

    private final JdbcTemplate jdbc;

    public CategoriaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<CategoriaProblema> MAPPER = (rs, fila) -> new CategoriaProblema(
            rs.getLong("id_categoria"),
            rs.getString("nombre_categoria"),
            rs.getString("descripcion"),
            rs.getString("nivel_gravedad"),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT id_categoria, nombre_categoria, descripcion, nivel_gravedad, estado
            FROM categorias_problema
            """;

    public List<CategoriaProblema> listar() {
        return jdbc.query(SELECT + " ORDER BY nombre_categoria", MAPPER);
    }

    public Optional<CategoriaProblema> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_categoria = ?", MAPPER, id).stream().findFirst();
    }
}
