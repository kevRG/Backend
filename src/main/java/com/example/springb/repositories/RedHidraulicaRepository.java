package com.example.springb.repositories;

import com.example.springb.models.RedHidraulica;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla redes_hidraulicas.
 */
@Repository
public class RedHidraulicaRepository {

    private final JdbcTemplate jdbc;

    public RedHidraulicaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<RedHidraulica> MAPPER = (rs, fila) -> new RedHidraulica(
            rs.getLong("id_red"),
            rs.getString("nombre_red"),
            rs.getString("tipo_red"),
            aDouble(rs.getBigDecimal("longitud_metros")),
            rs.getObject("fecha_instalacion", LocalDate.class),
            rs.getString("estado"),
            rs.getString("descripcion"));

    private static final String SELECT = """
            SELECT id_red, nombre_red, tipo_red, longitud_metros, fecha_instalacion, estado, descripcion
            FROM redes_hidraulicas
            """;

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<RedHidraulica> listar() {
        return jdbc.query(SELECT + " ORDER BY nombre_red", MAPPER);
    }

    public Optional<RedHidraulica> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_red = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otra red (distinta de idExcluido) ya tiene ese nombre. */
    public boolean existeNombre(String nombre, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM redes_hidraulicas WHERE LOWER(nombre_red) = LOWER(?) AND id_red <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, nombre, idExcluido) > 0;
    }

    public RedHidraulica crear(RedHidraulica r) {
        String sql = """
                INSERT INTO redes_hidraulicas (nombre_red, tipo_red, longitud_metros, fecha_instalacion, estado, descripcion)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_red
                """;
        Long id = jdbc.queryForObject(sql, Long.class, r.getNombreRed(), r.getTipoRed(), r.getLongitudMetros(),
                r.getFechaInstalacion(), r.getEstado(), r.getDescripcion());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la red no existe). */
    public int actualizar(Long id, RedHidraulica r) {
        String sql = """
                UPDATE redes_hidraulicas
                SET nombre_red = ?, tipo_red = ?, longitud_metros = ?, fecha_instalacion = ?, estado = ?, descripcion = ?
                WHERE id_red = ?
                """;
        return jdbc.update(sql, r.getNombreRed(), r.getTipoRed(), r.getLongitudMetros(), r.getFechaInstalacion(),
                r.getEstado(), r.getDescripcion(), id);
    }

    /** Regresa cuántas filas borró (0 si la red no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM redes_hidraulicas WHERE id_red = ?", id);
    }
}
