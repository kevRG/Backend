package com.example.springb.repositories;

import com.example.springb.models.Vivienda;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla viviendas con el nombre de su colonia (JOIN a colonias).
 */
@Repository
public class ViviendaRepository {

    private final JdbcTemplate jdbc;

    public ViviendaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Vivienda> MAPPER = (rs, fila) -> new Vivienda(
            rs.getLong("id_vivienda"),
            largoONull(rs, "id_colonia"),
            rs.getString("nombre_colonia"),
            largoONull(rs, "id_ciudadano"),
            rs.getString("calle"),
            rs.getString("numero_exterior"),
            rs.getString("numero_interior"),
            rs.getString("referencia"),
            enteroONull(rs, "numero_habitantes"),
            rs.getString("tipo_vivienda"));

    private static final String SELECT = """
            SELECT v.id_vivienda, v.id_colonia, c.nombre_colonia, v.id_ciudadano, v.calle,
                   v.numero_exterior, v.numero_interior, v.referencia, v.numero_habitantes, v.tipo_vivienda
            FROM viviendas v
            LEFT JOIN colonias c ON c.id_colonia = v.id_colonia
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    private static Integer enteroONull(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    public List<Vivienda> listar() {
        return jdbc.query(SELECT + " ORDER BY v.id_vivienda", MAPPER);
    }

    public List<Vivienda> listarPorCiudadano(Long idCiudadano) {
        return jdbc.query(SELECT + " WHERE v.id_ciudadano = ? ORDER BY v.id_vivienda", MAPPER, idCiudadano);
    }

    public Optional<Vivienda> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE v.id_vivienda = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeColonia(Long idColonia) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM colonias WHERE id_colonia = ?", Integer.class, idColonia) > 0;
    }

    public boolean existeCiudadano(Long idCiudadano) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ciudadanos WHERE id_ciudadano = ?", Integer.class, idCiudadano) > 0;
    }

    /**
     * true si otra vivienda (distinta de idExcluido) tiene la misma dirección en la colonia.
     * Se compara sin mayúsculas ni espacios de más; un número interior vacío cuenta como igual a otro vacío.
     */
    public boolean existeDireccion(Long idColonia, String calle, String numeroExterior, String numeroInterior,
                                   Long idExcluido) {
        String sql = """
                SELECT COUNT(*) FROM viviendas
                WHERE id_colonia = ?
                  AND LOWER(TRIM(calle)) = LOWER(TRIM(?))
                  AND LOWER(TRIM(numero_exterior)) = LOWER(TRIM(?))
                  AND LOWER(TRIM(COALESCE(numero_interior, ''))) = LOWER(TRIM(COALESCE(?, '')))
                  AND id_vivienda <> COALESCE(?, -1)
                """;
        return jdbc.queryForObject(sql, Integer.class, idColonia, calle, numeroExterior, numeroInterior, idExcluido) > 0;
    }

    public Vivienda crear(Vivienda v) {
        String sql = """
                INSERT INTO viviendas (id_colonia, id_ciudadano, calle, numero_exterior, numero_interior,
                                       referencia, numero_habitantes, tipo_vivienda)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_vivienda
                """;
        Long id = jdbc.queryForObject(sql, Long.class, v.getIdColonia(), v.getIdCiudadano(), v.getCalle(),
                v.getNumeroExterior(), v.getNumeroInterior(), v.getReferencia(), v.getNumeroHabitantes(),
                v.getTipoVivienda());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si la vivienda no existe). */
    public int actualizar(Long id, Vivienda v) {
        String sql = """
                UPDATE viviendas
                SET id_colonia = ?, id_ciudadano = ?, calle = ?, numero_exterior = ?, numero_interior = ?,
                    referencia = ?, numero_habitantes = ?, tipo_vivienda = ?
                WHERE id_vivienda = ?
                """;
        return jdbc.update(sql, v.getIdColonia(), v.getIdCiudadano(), v.getCalle(), v.getNumeroExterior(),
                v.getNumeroInterior(), v.getReferencia(), v.getNumeroHabitantes(), v.getTipoVivienda(), id);
    }
}
