package com.example.springb.repositories;

import com.example.springb.models.RedColonia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla redes_colonias (llave compuesta id_red + id_colonia) con los nombres
 * de la red y de la colonia (JOIN).
 */
@Repository
public class RedColoniaRepository {

    private final JdbcTemplate jdbc;

    public RedColoniaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<RedColonia> MAPPER = (rs, fila) -> new RedColonia(
            rs.getLong("id_red"),
            rs.getString("nombre_red"),
            rs.getLong("id_colonia"),
            rs.getString("nombre_colonia"),
            rs.getObject("fecha_inicio_servicio", LocalDate.class));

    private static final String SELECT = """
            SELECT rc.id_red, r.nombre_red, rc.id_colonia, c.nombre_colonia, rc.fecha_inicio_servicio
            FROM redes_colonias rc
            LEFT JOIN redes_hidraulicas r ON r.id_red = rc.id_red
            LEFT JOIN colonias c ON c.id_colonia = rc.id_colonia
            """;

    public List<RedColonia> listar() {
        return jdbc.query(SELECT + " ORDER BY rc.id_red, rc.id_colonia", MAPPER);
    }

    public List<RedColonia> listarPorRed(Long idRed) {
        return jdbc.query(SELECT + " WHERE rc.id_red = ? ORDER BY c.nombre_colonia", MAPPER, idRed);
    }

    public List<RedColonia> listarPorColonia(Long idColonia) {
        return jdbc.query(SELECT + " WHERE rc.id_colonia = ? ORDER BY r.nombre_red", MAPPER, idColonia);
    }

    public Optional<RedColonia> buscar(Long idRed, Long idColonia) {
        return jdbc.query(SELECT + " WHERE rc.id_red = ? AND rc.id_colonia = ?", MAPPER, idRed, idColonia)
                .stream().findFirst();
    }

    public boolean existeRed(Long idRed) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM redes_hidraulicas WHERE id_red = ?", Integer.class, idRed) > 0;
    }

    public boolean existeColonia(Long idColonia) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM colonias WHERE id_colonia = ?", Integer.class, idColonia) > 0;
    }

    public RedColonia crear(Long idRed, Long idColonia, LocalDate fechaInicioServicio) {
        String sql = "INSERT INTO redes_colonias (id_red, id_colonia, fecha_inicio_servicio) VALUES (?, ?, ?)";
        jdbc.update(sql, idRed, idColonia, fechaInicioServicio);
        return buscar(idRed, idColonia).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la relación no existe). */
    public int actualizarFecha(Long idRed, Long idColonia, LocalDate fechaInicioServicio) {
        String sql = "UPDATE redes_colonias SET fecha_inicio_servicio = ? WHERE id_red = ? AND id_colonia = ?";
        return jdbc.update(sql, fechaInicioServicio, idRed, idColonia);
    }

    /** Regresa cuántas filas borró (0 si la relación no existe). */
    public int eliminar(Long idRed, Long idColonia) {
        return jdbc.update("DELETE FROM redes_colonias WHERE id_red = ? AND id_colonia = ?", idRed, idColonia);
    }
}
