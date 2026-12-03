package com.example.springb.repositories;

import com.example.springb.models.Reporte;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla reportes. idCiudadano sale de la vivienda del reporte (JOIN a viviendas)
 * y fotografia es la primera evidencia guardada en evidencias_reporte.
 */
@Repository
public class ReporteRepository {

    private final JdbcTemplate jdbc;

    public ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Reporte> MAPPER = (rs, fila) -> new Reporte(
            rs.getLong("id_reporte"),
            largoONull(rs, "id_ciudadano"),
            largoONull(rs, "id_categoria"),
            largoONull(rs, "id_vivienda"),
            largoONull(rs, "id_tuberia"),
            rs.getString("titulo"),
            rs.getString("descripcion"),
            rs.getObject("fecha_reporte", LocalDate.class),
            rs.getObject("hora_reporte", LocalTime.class),
            rs.getString("ubicacion"),
            rs.getString("fotografia"),
            rs.getString("nivel_prioridad"),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT r.id_reporte, v.id_ciudadano, r.id_categoria, r.id_vivienda, r.id_tuberia,
                   r.titulo, r.descripcion, r.fecha_reporte, r.hora_reporte, r.ubicacion,
                   (SELECT e.url_fotografia FROM evidencias_reporte e
                    WHERE e.id_reporte = r.id_reporte
                    ORDER BY e.id_evidencia LIMIT 1) AS fotografia,
                   r.nivel_prioridad, r.estado
            FROM reportes r
            LEFT JOIN viviendas v ON v.id_vivienda = r.id_vivienda
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Reporte> listar() {
        return jdbc.query(SELECT + " ORDER BY r.id_reporte", MAPPER);
    }

    public Optional<Reporte> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE r.id_reporte = ?", MAPPER, id).stream().findFirst();
    }

    /** Reportes con ese estado, del más antiguo al más reciente (fecha, hora e id). */
    public List<Reporte> listarPorEstado(String estado) {
        String sql = SELECT + " WHERE r.estado = ? ORDER BY r.fecha_reporte, r.hora_reporte, r.id_reporte";
        return jdbc.query(sql, MAPPER, estado);
    }

    public boolean existeCiudadano(Long idCiudadano) {
        String sql = "SELECT COUNT(*) FROM ciudadanos WHERE id_ciudadano = ?";
        return jdbc.queryForObject(sql, Integer.class, idCiudadano) > 0;
    }

    public boolean existeCategoria(Long idCategoria) {
        String sql = "SELECT COUNT(*) FROM categorias_problema WHERE id_categoria = ?";
        return jdbc.queryForObject(sql, Integer.class, idCategoria) > 0;
    }

    public boolean existeTuberia(Long idTuberia) {
        String sql = "SELECT COUNT(*) FROM tuberias WHERE id_tuberia = ?";
        return jdbc.queryForObject(sql, Integer.class, idTuberia) > 0;
    }

    /** true si la vivienda existe y está registrada a nombre de ese ciudadano. */
    public boolean viviendaEsDeCiudadano(Long idVivienda, Long idCiudadano) {
        String sql = "SELECT COUNT(*) FROM viviendas WHERE id_vivienda = ? AND id_ciudadano = ?";
        return jdbc.queryForObject(sql, Integer.class, idVivienda, idCiudadano) > 0;
    }

    /** La primera vivienda registrada del ciudadano, si tiene alguna. */
    public Optional<Long> primeraVivienda(Long idCiudadano) {
        String sql = "SELECT id_vivienda FROM viviendas WHERE id_ciudadano = ? ORDER BY id_vivienda LIMIT 1";
        return jdbc.queryForList(sql, Long.class, idCiudadano).stream().findFirst();
    }

    /** Inserta el reporte y, si trae fotografía, la guarda como su primera evidencia. */
    public Reporte crear(Reporte reporte) {
        String sql = """
                INSERT INTO reportes (id_vivienda, id_categoria, id_tuberia, titulo, descripcion,
                                      fecha_reporte, hora_reporte, ubicacion, nivel_prioridad, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_reporte
                """;
        Long id = jdbc.queryForObject(sql, Long.class,
                reporte.getIdVivienda(), reporte.getIdCategoria(), reporte.getIdTuberia(),
                reporte.getTitulo(), reporte.getDescripcion(), reporte.getFechaReporte(),
                reporte.getHoraReporte(), reporte.getUbicacion(), reporte.getNivelPrioridad(),
                reporte.getEstado());
        if (reporte.getFotografia() != null) {
            String evidencia = """
                    INSERT INTO evidencias_reporte (id_reporte, url_fotografia, fecha_carga)
                    VALUES (?, ?, CURRENT_TIMESTAMP)
                    """;
            jdbc.update(evidencia, id, reporte.getFotografia());
        }
        return buscarPorId(id).orElseThrow();
    }

    /** Cambia los datos del reporte (la fecha, la hora y las fotografías no cambian). Regresa las filas cambiadas. */
    public int actualizar(Long id, Reporte reporte) {
        String sql = """
                UPDATE reportes
                SET id_vivienda = ?, id_categoria = ?, id_tuberia = ?, titulo = ?, descripcion = ?,
                    ubicacion = ?, nivel_prioridad = ?, estado = ?
                WHERE id_reporte = ?
                """;
        return jdbc.update(sql, reporte.getIdVivienda(), reporte.getIdCategoria(), reporte.getIdTuberia(),
                reporte.getTitulo(), reporte.getDescripcion(), reporte.getUbicacion(),
                reporte.getNivelPrioridad(), reporte.getEstado(), id);
    }

    /** Cambia estado y prioridad. Regresa las filas cambiadas (0 si el reporte no existe). */
    public int cambiarEstado(Long id, String estado, String nivelPrioridad) {
        String sql = "UPDATE reportes SET estado = ?, nivel_prioridad = ? WHERE id_reporte = ?";
        return jdbc.update(sql, estado, nivelPrioridad, id);
    }

    /**
     * Cambia el estado solo si el reporte sigue en estadoActual. Regresa 0 si otro usuario ya lo
     * cambió, así dos personas no atienden el mismo reporte.
     */
    public int cambiarEstadoSi(Long id, String estadoActual, String estadoNuevo) {
        String sql = "UPDATE reportes SET estado = ? WHERE id_reporte = ? AND estado = ?";
        return jdbc.update(sql, estadoNuevo, id, estadoActual);
    }

    /** Borra las fotografías del reporte y luego el reporte. Regresa las filas borradas de reportes. */
    public int eliminar(Long id) {
        jdbc.update("DELETE FROM evidencias_reporte WHERE id_reporte = ?", id);
        return jdbc.update("DELETE FROM reportes WHERE id_reporte = ?", id);
    }
}