package com.example.springb.repositories;

import com.example.springb.models.Municipio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla municipios.
 */
@Repository
public class MunicipioRepository {

    private final JdbcTemplate jdbc;

    public MunicipioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Municipio> MAPPER = (rs, fila) -> new Municipio(
            rs.getLong("id_municipio"),
            rs.getString("nombre_municipio"));

    private static final String SELECT = "SELECT id_municipio, nombre_municipio FROM municipios";

    public List<Municipio> listar() {
        return jdbc.query(SELECT + " ORDER BY nombre_municipio", MAPPER);
    }

    public Optional<Municipio> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_municipio = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otro municipio (distinto de idExcluido) ya tiene ese nombre. */
    public boolean existeNombre(String nombre, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM municipios WHERE LOWER(nombre_municipio) = LOWER(?) AND id_municipio <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, nombre, idExcluido) > 0;
    }

    public Municipio crear(String nombre) {
        Long id = jdbc.queryForObject("INSERT INTO municipios (nombre_municipio) VALUES (?) RETURNING id_municipio",
                Long.class, nombre);
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si el municipio no existe). */
    public int actualizar(Long id, String nombre) {
        return jdbc.update("UPDATE municipios SET nombre_municipio = ? WHERE id_municipio = ?", nombre, id);
    }

    /** Regresa cuántas filas borró (0 si el municipio no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM municipios WHERE id_municipio = ?", id);
    }
}
