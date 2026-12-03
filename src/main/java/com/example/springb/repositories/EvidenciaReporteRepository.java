package com.example.springb.repositories;

import com.example.springb.models.EvidenciaReporte;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla evidencias_reporte (fotografías de los reportes).
 */
@Repository
public class EvidenciaReporteRepository {

    private final JdbcTemplate jdbc;

    public EvidenciaReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<EvidenciaReporte> MAPPER = (rs, fila) -> new EvidenciaReporte(
            rs.getLong("id_evidencia"),
            largoONull(rs, "id_reporte"),
            rs.getString("url_fotografia"),
            rs.getString("descripcion"),
            rs.getObject("fecha_carga", LocalDateTime.class));

    private static final String SELECT = """
            SELECT id_evidencia, id_reporte, url_fotografia, descripcion, fecha_carga
            FROM evidencias_reporte
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<EvidenciaReporte> listar() {
        return jdbc.query(SELECT + " ORDER BY id_reporte, id_evidencia", MAPPER);
    }

    public List<EvidenciaReporte> listarPorReporte(Long idReporte) {
        return jdbc.query(SELECT + " WHERE id_reporte = ? ORDER BY id_evidencia", MAPPER, idReporte);
    }

    public Optional<EvidenciaReporte> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_evidencia = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeReporte(Long idReporte) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM reportes WHERE id_reporte = ?", Integer.class, idReporte) > 0;
    }

    public int contarPorReporte(Long idReporte) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM evidencias_reporte WHERE id_reporte = ?", Integer.class, idReporte);
    }

    public EvidenciaReporte crear(Long idReporte, String urlFotografia, String descripcion) {
        String sql = """
                INSERT INTO evidencias_reporte (id_reporte, url_fotografia, descripcion, fecha_carga)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                RETURNING id_evidencia
                """;
        Long id = jdbc.queryForObject(sql, Long.class, idReporte, urlFotografia, descripcion);
        return buscarPorId(id).orElseThrow();
    }

    /** Cambia la foto y su descripción. Regresa cuántas filas cambió. */
    public int actualizar(Long id, String urlFotografia, String descripcion) {
        return jdbc.update("UPDATE evidencias_reporte SET url_fotografia = ?, descripcion = ? WHERE id_evidencia = ?",
                urlFotografia, descripcion, id);
    }

    /** Regresa cuántas filas borró (0 si no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM evidencias_reporte WHERE id_evidencia = ?", id);
    }
}
