package com.example.springb.repositories;

import com.example.springb.models.Abastecimiento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla abastecimientos con los nombres del depósito, la fuente y el
 * responsable (LEFT JOIN a depositos, fuentes_abastecimiento y usuarios).
 */
@Repository
public class AbastecimientoRepository {

    private final JdbcTemplate jdbc;

    public AbastecimientoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Abastecimiento> MAPPER = (rs, fila) -> new Abastecimiento(
            rs.getLong("id_abastecimiento"),
            largoONull(rs, "id_deposito"),
            rs.getString("nombre_deposito"),
            largoONull(rs, "id_fuente"),
            rs.getString("nombre_fuente"),
            largoONull(rs, "id_usuario_responsable"),
            rs.getString("nombre_responsable"),
            rs.getObject("fecha_hora", LocalDateTime.class),
            aDouble(rs.getBigDecimal("litros_recibidos")),
            rs.getString("observaciones"));

    private static final String SELECT = """
            SELECT a.id_abastecimiento, a.id_deposito, d.nombre_deposito, a.id_fuente, f.nombre_fuente,
                   a.id_usuario_responsable,
                   CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS nombre_responsable,
                   a.fecha_hora, a.litros_recibidos, a.observaciones
            FROM abastecimientos a
            LEFT JOIN depositos d ON d.id_deposito = a.id_deposito
            LEFT JOIN fuentes_abastecimiento f ON f.id_fuente = a.id_fuente
            LEFT JOIN usuarios u ON u.id_usuario = a.id_usuario_responsable
            """;

    private static final String ORDEN = " ORDER BY a.fecha_hora DESC, a.id_abastecimiento DESC";

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<Abastecimiento> listar() {
        return jdbc.query(SELECT + ORDEN, MAPPER);
    }

    public List<Abastecimiento> listarPorDeposito(Long idDeposito) {
        return jdbc.query(SELECT + " WHERE a.id_deposito = ?" + ORDEN, MAPPER, idDeposito);
    }

    public List<Abastecimiento> listarPorFuente(Long idFuente) {
        return jdbc.query(SELECT + " WHERE a.id_fuente = ?" + ORDEN, MAPPER, idFuente);
    }

    public Optional<Abastecimiento> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE a.id_abastecimiento = ?", MAPPER, id).stream().findFirst();
    }

    public boolean existeDeposito(Long idDeposito) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM depositos WHERE id_deposito = ?", Integer.class, idDeposito) > 0;
    }

    public boolean existeUsuario(Long idUsuario) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM usuarios WHERE id_usuario = ?", Integer.class, idUsuario) > 0;
    }

    public Abastecimiento crear(Abastecimiento a) {
        String sql = """
                INSERT INTO abastecimientos (id_deposito, id_fuente, id_usuario_responsable, fecha_hora,
                                             litros_recibidos, observaciones)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_abastecimiento
                """;
        Long id = jdbc.queryForObject(sql, Long.class, a.getIdDeposito(), a.getIdFuente(), a.getIdUsuarioResponsable(),
                a.getFechaHora(), a.getLitrosRecibidos(), a.getObservaciones());
        return buscarPorId(id).orElseThrow();
    }

    /** Cambia depósito, fuente, fecha, litros y observaciones (no el responsable). Regresa las filas cambiadas. */
    public int actualizar(Long id, Abastecimiento a) {
        String sql = """
                UPDATE abastecimientos
                SET id_deposito = ?, id_fuente = ?, fecha_hora = ?, litros_recibidos = ?, observaciones = ?
                WHERE id_abastecimiento = ?
                """;
        return jdbc.update(sql, a.getIdDeposito(), a.getIdFuente(), a.getFechaHora(), a.getLitrosRecibidos(),
                a.getObservaciones(), id);
    }

    /** Regresa cuántas filas borró (0 si no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM abastecimientos WHERE id_abastecimiento = ?", id);
    }
}
