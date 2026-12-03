package com.example.springb.services;

import com.example.springb.models.Especialidad;
import com.example.springb.repositories.EspecialidadRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Catálogo de especialidades de los técnicos (tabla especialidades de Neon).
 */
@Service
public class EspecialidadService {

    private final EspecialidadRepository especialidades;

    public EspecialidadService(EspecialidadRepository especialidades) {
        this.especialidades = especialidades;
    }

    public List<Especialidad> obtenerTodas() {
        return especialidades.listar();
    }
}
