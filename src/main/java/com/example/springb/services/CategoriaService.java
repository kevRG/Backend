package com.example.springb.services;

import com.example.springb.models.CategoriaProblema;
import com.example.springb.repositories.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Catálogo de categorías de problema (tabla categorias_problema de Neon).
 */
@Service
public class CategoriaService {

    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    public List<CategoriaProblema> obtenerTodas() {
        return categorias.listar();
    }

    /** 404 si la categoría no existe. */
    public CategoriaProblema obtener(Long id) {
        return categorias.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la categoría con id " + id));
    }
}
