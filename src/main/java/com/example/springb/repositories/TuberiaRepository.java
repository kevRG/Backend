package com.example.springb.repositories;

import com.example.springb.models.Tuberia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla tuberias con el nombre de su red (JOIN a redes_hidraulicas).
 */
@Repository
public class TuberiaRepository {

    private final JdbcTemplate jdbc;

    public TuberiaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Tuberia> MAPPER = (rs, fila) -> new Tuberia(
            rs.getLong("id_tuberia"),
            largoONull(rs, "id_red"),
            rs.getString("nombre_red"),
            rs.getString("codigo_tuberia"),
            rs.getString("material"),
            aDouble(rs.getBigDecimal("diametro")),
            aDouble(rs.getBigDecimal("longitud_metros")),
            rs.getObject("fecha_instalacion", LocalDate.class),
            rs.getString("estado"),
            rs.getString("ubicacion"));

    private static final String SELECT = """
            SELECT t.id_tuberia, t.id_red, r.nombre_red, t.codigo_tuberia, t.material, t.diametro,
                   t.longitud_metros, t.fecha_instalacion, t.estado, t.ubicacion
            FROM tuberias t
            LEFT JOIN redes_hidraulicas r ON r.id_red = t.id_red
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<Tuberia> listar() {
        return jdbc.query(SELECT + " ORDER BY t.codigo_tuberia", MAPPER);
    }

    public List<Tuberia> listarPorRed(Long idRed) {
        return jdbc.query(SELECT + " WHERE t.id_red = ? ORDER BY t.codigo_tuberia", MAPPER, idRed);
    }

    public Optional<Tuberia> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE t.id_tuberia = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeRed(Long idRed) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM redes_hidraulicas WHERE id_red = ?", Integer.class, idRed) > 0;
    }

    /** true si otra tubería (distinta de idExcluido) ya tiene ese código. */
    public boolean existeCodigo(String codigo, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM tuberias WHERE LOWER(codigo_tuberia) = LOWER(?) AND id_tuberia <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, codigo, idExcluido) > 0;
    }

    public Tuberia crear(Tuberia t) {
        String sql = """
                INSERT INTO tuberias (id_red, codigo_tuberia, material, diametro, longitud_metros, fecha_instalacion, estado, ubicacion)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_tuberia
                """;
        Long id = jdbc.queryForObject(sql, Long.class, t.getIdRed(), t.getCodigoTuberia(), t.getMaterial(),
                t.getDiametro(), t.getLongitudMetros(), t.getFechaInstalacion(), t.getEstado(), t.getUbicacion());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la tubería no existe). */
    public int actualizar(Long id, Tuberia t) {
        String sql = """
                UPDATE tuberias
                SET id_red = ?, codigo_tuberia = ?, material = ?, diametro = ?, longitud_metros = ?,
                    fecha_instalacion = ?, estado = ?, ubicacion = ?
                WHERE id_tuberia = ?
                """;
        return jdbc.update(sql, t.getIdRed(), t.getCodigoTuberia(), t.getMaterial(), t.getDiametro(),
                t.getLongitudMetros(), t.getFechaInstalacion(), t.getEstado(), t.getUbicacion(), id);
    }

    /** Regresa cuántas filas borró (0 si la tubería no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM tuberias WHERE id_tuberia = ?", id);
    }
}
