package com.example.springb.services;

import com.example.springb.dto.CreateRolRequest;
import com.example.springb.models.Rol;
import com.example.springb.repositories.RolRepository;
import com.example.springb.security.Roles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Reglas de los roles. Los datos se guardan en la tabla roles de Neon (RolRepository), la misma que usa
 * la autenticación, por eso los nombres se guardan en minúsculas y los roles base no se pueden cambiar.
 */
@Service
public class RolService {

    /** Roles que usa la autenticación: no se pueden renombrar ni eliminar. */
    private static final Set<String> ROLES_BASE = Set.of(Roles.ADMIN, Roles.TECNICO, Roles.CIUDADANO);

    private final RolRepository roles;

    public RolService(RolRepository roles) {
        this.roles = roles;
    }

    public List<Rol> obtenerTodos() {
        return roles.listar();
    }

    public Optional<Rol> obtenerPorId(Long id) {
        return roles.buscarPorId(id);
    }

    /** Igual que obtenerPorId, pero responde 404 si el rol no existe. */
    public Rol obtener(Long id) {
        return roles.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el rol con id " + id));
    }

    /** Crea el rol con estado "activo". 400 si un dato no es válido y 409 si el nombre ya existe. */
    public Rol crear(CreateRolRequest request) {
        validar(request);
        String nombre = normalizar(request.getNombreRol());
        if (roles.existeNombre(nombre, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el rol " + nombre);
        }
        return roles.crear(nombre, limpiar(request.getDescripcion()));
    }

    /** Cambia el nombre y la descripción. 404 si no existe, 400 si es un rol base que se quiere renombrar y 409 si el nombre ya existe. */
    public Rol actualizar(Long id, CreateRolRequest request) {
        Rol actual = obtener(id);
        validar(request);
        String nombre = normalizar(request.getNombreRol());
        if (ROLES_BASE.contains(actual.getNombreRol()) && !actual.getNombreRol().equals(nombre)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El rol " + actual.getNombreRol() + " lo usa la autenticación y no se puede renombrar");
        }
        if (roles.existeNombre(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el rol " + nombre);
        }
        roles.actualizar(id, nombre, limpiar(request.getDescripcion()));
        return obtener(id);
    }

    /** Borra el rol. 404 si no existe, 400 si es un rol base y 409 si hay usuarios con ese rol. */
    public void eliminar(Long id) {
        Rol actual = obtener(id);
        if (ROLES_BASE.contains(actual.getNombreRol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El rol " + actual.getNombreRol() + " lo usa la autenticación y no se puede eliminar");
        }
        try {
            roles.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar el rol: hay usuarios que lo tienen");
        }
    }

    private void validar(CreateRolRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cuerpo de la petición es obligatorio");
        }
        if (request.getNombreRol() == null || request.getNombreRol().isBlank()
                || request.getNombreRol().trim().length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nombreRol es obligatorio y tiene máximo 40 caracteres");
        }
        if (request.getDescripcion() != null && request.getDescripcion().length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "descripcion tiene máximo 150 caracteres");
        }
    }

    /** Los roles se guardan en minúsculas, como los compara la autenticación ("tecnico", no "Técnico"). */
    private String normalizar(String nombre) {
        return nombre.trim().toLowerCase();
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
