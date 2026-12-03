package com.example.springb.repositories;

import com.example.springb.models.Deposito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Consultas de la tabla depositos, con el nombre de su colonia (JOIN a colonias). */
@Repository
public class DepositoRepository {

    private final JdbcTemplate jdbc;

    public DepositoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Deposito> MAPPER = (rs, fila) -> new Deposito(
            rs.getLong("id_deposito"),
            largoONull(rs, "id_red"),
            largoONull(rs, "id_colonia"),
            rs.getString("nombre_colonia"),
            rs.getString("nombre_deposito"),
            aDouble(rs.getBigDecimal("capacidad_litros")),
            aDouble(rs.getBigDecimal("nivel_actual_litros")),
            rs.getString("tipo_deposito"),
            rs.getString("ubicacion"),
            rs.getObject("fecha_instalacion", LocalDate.class),
            rs.getString("estado"));

    private static final String SELECT = """
            SELECT d.id_deposito, d.id_red, d.id_colonia, c.nombre_colonia, d.nombre_deposito,
                   d.capacidad_litros, d.nivel_actual_litros, d.tipo_deposito, d.ubicacion,
                   d.fecha_instalacion, d.estado
            FROM depositos d
            LEFT JOIN colonias c ON c.id_colonia = d.id_colonia
            """;

    private static Long largoONull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }

    public List<Deposito> listar() {
        return jdbc.query(SELECT + " ORDER BY d.id_deposito", MAPPER);
    }

    public Optional<Deposito> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE d.id_deposito = ?", MAPPER, id).stream().findFirst();
    }

    /** La red y la colonia deben estar ligadas en redes_colonias (llave foránea compuesta). */
    public boolean existeRedColonia(Long idRed, Long idColonia) {
        String sql = "SELECT COUNT(*) FROM redes_colonias WHERE id_red = ? AND id_colonia = ?";
        return jdbc.queryForObject(sql, Integer.class, idRed, idColonia) > 0;
    }

    public Deposito crear(Deposito d) {
        String sql = """
                INSERT INTO depositos (id_red, id_colonia, nombre_deposito, capacidad_litros, nivel_actual_litros,
                                       tipo_deposito, ubicacion, fecha_instalacion, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_deposito
                """;
        Long id = jdbc.queryForObject(sql, Long.class, d.getIdRed(), d.getIdColonia(), d.getNombreDeposito(),
                d.getCapacidadLitros(), d.getNivelActualLitros(), d.getTipoDeposito(), d.getUbicacion(),
                d.getFechaInstalacion(), d.getEstado());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si el depósito no existe). */
    public int actualizar(Long id, Deposito d) {
        String sql = """
                UPDATE depositos
                SET id_red = ?, id_colonia = ?, nombre_deposito = ?, capacidad_litros = ?, nivel_actual_litros = ?,
                    tipo_deposito = ?, ubicacion = ?, fecha_instalacion = ?, estado = ?
                WHERE id_deposito = ?
                """;
        return jdbc.update(sql, d.getIdRed(), d.getIdColonia(), d.getNombreDeposito(), d.getCapacidadLitros(),
                d.getNivelActualLitros(), d.getTipoDeposito(), d.getUbicacion(), d.getFechaInstalacion(),
                d.getEstado(), id);
    }

    /** Regresa cuántas filas borró (0 si el depósito no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM depositos WHERE id_deposito = ?", id);
    }
}