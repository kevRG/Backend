package com.example.springb.services;

import com.example.springb.dto.LoginRequest;
import com.example.springb.dto.LoginResponse;
import com.example.springb.dto.RegistroRequest;
import com.example.springb.dto.UsuarioResponse;
import com.example.springb.models.UsuarioAuth;
import com.example.springb.repositories.UsuarioRepository;
import com.example.springb.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final JwtService jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UsuarioRepository usuarios, JwtService jwt) {
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    public UsuarioResponse registrar(RegistroRequest request) {
        String[] partes = request.name().trim().split("\\s+", 3);
        boolean conApellidos = request.apellidoPaterno() != null && !request.apellidoPaterno().isBlank();
        String nombre = conApellidos ? request.name().trim() : partes[0];
        String apellidoPaterno = conApellidos ? request.apellidoPaterno().trim() : (partes.length > 1 ? partes[1] : null);
        String apellidoMaterno = conApellidos
                ? (request.apellidoMaterno() == null || request.apellidoMaterno().isBlank() ? null : request.apellidoMaterno().trim())
                : (partes.length > 2 ? partes[2] : null);
        String correo = request.email().trim().toLowerCase();
        String password = request.password();
        String rol = request.role() == null || request.role().isBlank()
                ? Roles.POR_DEFECTO
                : request.role().trim().toLowerCase();

        if (rol.equals(Roles.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No se puede registrar una cuenta de administrador");
        }
        if (!usuarios.existeRol(rol)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol " + rol + " no existe");
        }
        if (usuarios.existeCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese email");
        }
        if (apellidoPaterno == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el nombre con al menos un apellido");
        }

        UsuarioAuth nuevo = usuarios.crear(nombre, apellidoPaterno, apellidoMaterno, correo, encoder.encode(password), rol);
        return UsuarioResponse.de(nuevo);
    }

    public LoginResponse login(LoginRequest request) {
        String correo = request.email().trim();
        String password = request.password();

        UsuarioAuth usuario = usuarios.buscarPorCorreo(correo)
                .filter(u -> encoder.matches(password, u.contrasenaHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Email o password incorrectos"));

        if (!usuario.estado().equalsIgnoreCase("activo")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta está inactiva");
        }

        String rolPedido = request.role();
        if (rolPedido != null && !rolPedido.isBlank() && !rolPedido.trim().equalsIgnoreCase(usuario.rol())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta cuenta no tiene el rol " + rolPedido.trim());
        }

        return new LoginResponse(jwt.crearToken(usuario), UsuarioResponse.de(usuario));
    }

    public UsuarioResponse yo(int id) {
        return usuarios.buscarPorId(id)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "La cuenta del token ya no existe"));
    }
}