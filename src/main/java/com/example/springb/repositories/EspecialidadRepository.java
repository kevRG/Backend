package com.example.springb.repositories;

import com.example.springb.models.Especialidad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Consultas de la tabla especialidades. Las especialidades nuevas las registra TecnicoRepository
 * cuando se da de alta un técnico.
 */
@Repository
public class EspecialidadRepository {

    private final JdbcTemplate jdbc;

    public EspecialidadRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Especialidad> MAPPER = (rs, fila) -> new Especialidad(
            rs.getLong("id_especialidad"),
            rs.getString("especialidad"));

    public List<Especialidad> listar() {
        return jdbc.query("SELECT id_especialidad, especialidad FROM especialidades ORDER BY especialidad", MAPPER);
    }
}
