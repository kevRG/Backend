package com.example.springb.repositories;

import com.example.springb.models.ModeloSensor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla modelos_sensor.
 */
@Repository
public class ModeloSensorRepository {

    private final JdbcTemplate jdbc;

    public ModeloSensorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<ModeloSensor> MAPPER = (rs, fila) -> new ModeloSensor(
            rs.getLong("id_modelo"),
            rs.getString("marca"),
            rs.getString("modelo"),
            rs.getString("tipo_sensor"));

    private static final String SELECT = "SELECT id_modelo, marca, modelo, tipo_sensor FROM modelos_sensor";

    public List<ModeloSensor> listar() {
        return jdbc.query(SELECT + " ORDER BY marca, modelo", MAPPER);
    }

    public Optional<ModeloSensor> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id_modelo = ?", MAPPER, id).stream().findFirst();
    }

    /** true si otro modelo (distinto de idExcluido) ya tiene esa marca y modelo. */
    public boolean existe(String marca, String modelo, Long idExcluido) {
        String sql = """
                SELECT COUNT(*) FROM modelos_sensor
                WHERE LOWER(marca) = LOWER(?) AND LOWER(modelo) = LOWER(?) AND id_modelo <> COALESCE(?, -1)
                """;
        return jdbc.queryForObject(sql, Integer.class, marca, modelo, idExcluido) > 0;
    }

    public ModeloSensor crear(ModeloSensor m) {
        String sql = "INSERT INTO modelos_sensor (marca, modelo, tipo_sensor) VALUES (?, ?, ?) RETURNING id_modelo";
        Long id = jdbc.queryForObject(sql, Long.class, m.getMarca(), m.getModelo(), m.getTipoSensor());
        return buscarPorId(id).orElseThrow();
    }

    /** Regresa cuántas filas cambió (0 si el modelo no existe). */
    public int actualizar(Long id, ModeloSensor m) {
        String sql = "UPDATE modelos_sensor SET marca = ?, modelo = ?, tipo_sensor = ? WHERE id_modelo = ?";
        return jdbc.update(sql, m.getMarca(), m.getModelo(), m.getTipoSensor(), id);
    }

    /** Regresa cuántas filas borró (0 si el modelo no existe). */
    public int eliminar(Long id) {
        return jdbc.update("DELETE FROM modelos_sensor WHERE id_modelo = ?", id);
    }
}
