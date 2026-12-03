package com.example.springb.services;

import com.example.springb.models.Ciudadano;
import com.example.springb.repositories.CiudadanoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Ciudadanos (tabla ciudadanos de Neon) con los datos de su cuenta.
 */
@Service
public class CiudadanoService {

    private final CiudadanoRepository ciudadanos;

    public CiudadanoService(CiudadanoRepository ciudadanos) {
        this.ciudadanos = ciudadanos;
    }

    public List<Ciudadano> obtenerTodos() {
        return ciudadanos.listar();
    }

    /** 404 si el ciudadano no existe. */
    public Ciudadano obtener(Long id) {
        return ciudadanos.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el ciudadano con id " + id));
    }
}
