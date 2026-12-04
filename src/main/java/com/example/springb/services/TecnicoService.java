package com.example.springb.services;

import com.example.springb.dto.CreateTecnicoDTO;
import com.example.springb.models.Tecnico;
import com.example.springb.repositories.TecnicoRepository;
import com.example.springb.security.Roles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de los técnicos. Un técnico es la ficha de una cuenta de usuarios con rol "tecnico":
 * se busca por su correo, y su nombre, apellidos y teléfono salen de esa cuenta.
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class TecnicoService {

    /** Mismos valores que usa el front (catálogo de disponibilidades). */
    private static final List<String> DISPONIBILIDADES = List.of("Disponible", "En servicio", "Fuera de turno");

    private final TecnicoRepository tecnicos;

    public TecnicoService(TecnicoRepository tecnicos) {
        this.tecnicos = tecnicos;
    }

    public List<Tecnico> obtenerTodos() {
        return tecnicos.listar();
    }

    public Optional<Tecnico> obtenerPorId(Long id) {
        return tecnicos.buscarPorId(id);
    }

    /** Igual que obtenerPorId, pero responde 404 si el técnico no existe. */
    public Tecnico obtener(Long id) {
        return tecnicos.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el técnico con id " + id));
    }

    /**
     * Crea la ficha del técnico para la cuenta con ese correo. 400 si un dato no es válido o la cuenta
     * no tiene rol tecnico, 404 si no hay cuenta con ese correo y 409 si la cuenta ya tiene ficha.
     * Nombre, apellidos y teléfono del DTO no se guardan aquí: se toman de la cuenta.
     */
    @Transactional
    public Tecnico crear(CreateTecnicoDTO dto) {
        validar(dto);
        if (estaVacio(dto.getCorreo())) {
            throw error("correo es obligatorio: es el de la cuenta del técnico");
        }
        String correo = dto.getCorreo().trim();
        Long idUsuario = tecnicos.buscarIdUsuario(correo, Roles.TECNICO).orElseThrow(() ->
                tecnicos.existeCorreo(correo)
                        ? error("La cuenta " + correo + " no tiene el rol " + Roles.TECNICO)
                        : new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con el correo " + correo));
        if (tecnicos.existeTecnicoDeUsuario(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta " + correo + " ya está registrada como técnico");
        }
        Long idEspecialidad = tecnicos.buscarOCrearEspecialidad(dto.getEspecialidad().trim());
        LocalDate fecha = dto.getFechaContratacion() != null ? dto.getFechaContratacion() : LocalDate.now();
        String disponibilidad = dto.getDisponibilidad() != null ? dto.getDisponibilidad().trim() : DISPONIBILIDADES.get(0);
        return tecnicos.crear(idUsuario, idEspecialidad, fecha, disponibilidad);
    }

    /** Cambia especialidad, fecha de contratación y disponibilidad (la cuenta no cambia). 404 si no existe y 400 si un dato no es válido. */
    @Transactional
    public Tecnico actualizar(Long id, CreateTecnicoDTO dto) {
        Tecnico actual = obtener(id);
        validar(dto);
        Long idEspecialidad = tecnicos.buscarOCrearEspecialidad(dto.getEspecialidad().trim());
        LocalDate fecha = dto.getFechaContratacion() != null ? dto.getFechaContratacion() : actual.getFechaContratacion();
        String disponibilidad = dto.getDisponibilidad() != null ? dto.getDisponibilidad().trim() : actual.getDisponibilidad();
        tecnicos.actualizar(id, idEspecialidad, fecha, disponibilidad);
        return obtener(id);
    }

    /** Borra la ficha del técnico (la cuenta de usuario se conserva). 404 si no existe y 409 si tiene asignaciones. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            tecnicos.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar el técnico: tiene reportes asignados");
        }
    }

    private void validar(CreateTecnicoDTO dto) {
        if (dto == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(dto.getEspecialidad()) || dto.getEspecialidad().trim().length() > 100) {
            throw error("especialidad es obligatoria y tiene máximo 100 caracteres");
        }
        if (dto.getDisponibilidad() != null && !DISPONIBILIDADES.contains(dto.getDisponibilidad().trim())) {
            throw error("disponibilidad debe ser una de: " + String.join(", ", DISPONIBILIDADES));
        }
        if (dto.getFechaContratacion() != null && dto.getFechaContratacion().isAfter(LocalDate.now())) {
            throw error("fechaContratacion no puede ser futura");
        }
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}