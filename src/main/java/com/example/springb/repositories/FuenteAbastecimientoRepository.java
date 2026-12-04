package com.example.springb.repositories;

import com.example.springb.models.FuenteAbastecimiento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla fuentes_abastecimiento.
 */
@Repository
public class FuenteAbastecimientoRepository {

    private final JdbcTemplate jdbc;

    public FuenteAbastecimientoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<FuenteAbastecimiento> MAPPER = (rs, fila) -> new FuenteAbastecimiento(
            rs.getLong("id_fuente"),
            rs.getString("nombre_fuente"),
            rs.getString("tipo_fuente"),
            rs.getString("ubicacion"),
            aDouble(rs.getBigDecimal("capacidad_suministro_litros")),
            rs.getString("descripcion"),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT id_fuente, nombre_fuente, tipo_fuente, ubicacion, capacidad_suministro_litros, descripcion, estado
            FROM fuentes_abastecimiento
            """;

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<FuenteAbastecimiento> listar() {
        return jdbc.query(SELECT + " ORDER BY nombre_fuente", MAPPER);
    }

    public Optional<FuenteAbastecimiento> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_fuente = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otra fuente (distinta de idExcluido) ya tiene ese nombre. */
    public boolean existeNombre(String nombre, Long idExcluido) {
        String sql = "SELECT COUNT(*) FROM fuentes_abastecimiento WHERE LOWER(nombre_fuente) = LOWER(?) AND id_fuente <> COALESCE(?, -1)";
        return jdbc.queryForObject(sql, Integer.class, nombre, idExcluido) > 0;
    }

    public FuenteAbastecimiento crear(FuenteAbastecimiento f) {
        String sql = """
                INSERT INTO fuentes_abastecimiento (nombre_fuente, tipo_fuente, ubicacion, capacidad_suministro_litros,
                                                    descripcion, estado)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_fuente
                """;
        Long id = jdbc.queryForObject(sql, Long.class, f.getNombreFuente(), f.getTipoFuente(), f.getUbicacion(),
                f.getCapacidadSuministroLitros(), f.getDescripcion(), f.getEstado());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la fuente no existe). */
    public int actualizar(Long id, FuenteAbastecimiento f) {
        String sql = """
                UPDATE fuentes_abastecimiento
                SET nombre_fuente = ?, tipo_fuente = ?, ubicacion = ?, capacidad_suministro_litros = ?,
                    descripcion = ?, estado = ?
                WHERE id_fuente = ?
                """;
        return jdbc.update(sql, f.getNombreFuente(), f.getTipoFuente(), f.getUbicacion(),
                f.getCapacidadSuministroLitros(), f.getDescripcion(), f.getEstado(), id);
    }

    /** Regresa cuántas filas borró (0 si la fuente no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM fuentes_abastecimiento WHERE id_fuente = ?", id);
    }
}
