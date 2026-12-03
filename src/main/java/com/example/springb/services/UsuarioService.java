package com.example.springb.services;

import com.example.springb.dto.CreateUsuarioDTO;
import com.example.springb.models.Usuario;
import com.example.springb.models.UsuarioAuth;
import com.example.springb.repositories.UsuarioRepository;
import com.example.springb.security.Roles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Reglas de las cuentas que administra /api/usuarios. Los datos se guardan en la tabla usuarios
 * de Neon (UsuarioRepository) y la contraseña se guarda solo como hash BCrypt: nunca se regresa.
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class UsuarioService {

    /** Mismos valores que usa el front (catálogo estados_usuario). */
    private static final List<String> ESTADOS = List.of("activo", "inactivo");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public List<Usuario> listarTodos() {
        return usuarios.listar();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarios.buscar(id);
    }

    /** Igual que buscarPorId, pero responde 404 si la cuenta no existe. */
    public Usuario obtener(Long id) {
        return usuarios.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario con id " + id));
    }

    /**
     * Crea la cuenta con estado "activo". nombreCompleto se separa igual que en el registro:
     * primera palabra = nombre, segunda = apellido paterno y el resto = apellido materno.
     * nombreUsuario no se guarda (la tabla no tiene esa columna). 400 si un dato no es válido
     * y 409 si el correo ya está registrado.
     */
    @Transactional
    public Usuario crear(CreateUsuarioDTO dto) {
        Datos datos = validar(dto);
        if (estaVacio(dto.getContrasena())) {
            throw error("contrasena es obligatoria");
        }
        validarContrasena(dto.getContrasena());
        if (usuarios.existeCorreo(datos.correo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con el correo " + datos.correo());
        }
        UsuarioAuth nuevo = usuarios.crear(datos.nombre(), datos.apellidoPaterno(), datos.apellidoMaterno(),
                datos.correo(), encoder.encode(dto.getContrasena()), datos.telefono(), datos.rol());
        return obtener((long) nuevo.id());
    }

    /**
     * Cambia nombre, correo, teléfono y rol. La contraseña solo cambia si se manda.
     * 404 si no existe, 400 si un dato no es válido y 409 si el correo es de otra cuenta.
     */
    @Transactional
    public Usuario actualizar(Long id, CreateUsuarioDTO dto) {
        obtener(id);
        Datos datos = validar(dto);
        if (!estaVacio(dto.getContrasena())) {
            validarContrasena(dto.getContrasena());
        }
        if (usuarios.existeCorreoDeOtro(datos.correo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otra cuenta con el correo " + datos.correo());
        }
        usuarios.actualizar(id, datos.nombre(), datos.apellidoPaterno(), datos.apellidoMaterno(),
                datos.correo(), datos.telefono(), datos.rol());
        if (!estaVacio(dto.getContrasena())) {
            usuarios.actualizarContrasena(id, encoder.encode(dto.getContrasena()));
        }
        if (Roles.CIUDADANO.equals(datos.rol())) {
            usuarios.asegurarFichaCiudadano(id);
        }
        return obtener(id);
    }

    /** Activa o desactiva la cuenta. 404 si no existe y 400 si el estado no es "activo" o "inactivo". */
    public Usuario cambiarEstado(Long id, String estado) {
        obtener(id);
        String nuevo = estado == null ? null : estado.trim().toLowerCase();
        if (!ESTADOS.contains(nuevo)) {
            throw error("estado debe ser activo o inactivo");
        }
        usuarios.cambiarEstado(id, nuevo);
        return obtener(id);
    }

    /** Borra la cuenta. 404 si no existe y 409 si tiene ficha de técnico, viviendas u otros registros. */
    @Transactional
    public void eliminar(Long id) {
        obtener(id);
        try {
            usuarios.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario: tiene registros relacionados (técnico, viviendas o abastecimientos). Mejor desactívalo");
        }
    }

    /** Datos ya validados y limpios de la cuenta. */
    private record Datos(String nombre, String apellidoPaterno, String apellidoMaterno,
                         String correo, String telefono, String rol) {
    }

    private Datos validar(CreateUsuarioDTO dto) {
        if (dto == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(dto.getNombreCompleto())) {
            throw error("nombreCompleto es obligatorio");
        }
        String[] partes = dto.getNombreCompleto().trim().split("\\s+", 3);
        if (partes.length < 2) {
            throw error("nombreCompleto debe incluir al menos un apellido");
        }
        for (String parte : partes) {
            if (parte.length() > 100) {
                throw error("El nombre y cada apellido tienen máximo 100 caracteres");
            }
        }
        if (estaVacio(dto.getCorreo())) {
            throw error("correo es obligatorio");
        }
        String correo = dto.getCorreo().trim().toLowerCase();
        if (correo.length() > 120 || !CORREO.matcher(correo).matches()) {
            throw error("correo no es válido (máximo 120 caracteres)");
        }
        String telefono = estaVacio(dto.getTelefono()) ? null : dto.getTelefono().trim();
        if (telefono != null && telefono.length() > 20) {
            throw error("telefono tiene máximo 20 caracteres");
        }
        if (estaVacio(dto.getRol())) {
            throw error("rol es obligatorio");
        }
        String rol = normalizarRol(dto.getRol());
        if (!usuarios.existeRol(rol)) {
            throw error("El rol " + dto.getRol().trim() + " no existe");
        }
        return new Datos(partes[0], partes[1], partes.length > 2 ? partes[2] : null, correo, telefono, rol);
    }

    private void validarContrasena(String contrasena) {
        if (contrasena.length() < 6 || contrasena.length() > 72) {
            throw error("contrasena debe tener entre 6 y 72 caracteres");
        }
    }

    /** "Técnico" → "tecnico": la tabla roles guarda los nombres en minúsculas y sin acentos. */
    private String normalizarRol(String rol) {
        String sinAcentos = Normalizer.normalize(rol.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase();
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}