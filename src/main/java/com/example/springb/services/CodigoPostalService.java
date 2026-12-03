package com.example.springb.services;

import com.example.springb.models.CodigoPostal;
import com.example.springb.repositories.CodigoPostalRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Códigos postales y su municipio (tabla codigo_postal de Neon). Las colonias se registran con un
 * código de esta tabla. Los errores se lanzan como ResponseStatusException.
 */
@Service
public class CodigoPostalService {

    private static final Pattern CINCO_DIGITOS = Pattern.compile("\\d{5}");

    private final CodigoPostalRepository codigos;

    public CodigoPostalService(CodigoPostalRepository codigos) {
        this.codigos = codigos;
    }

    public List<CodigoPostal> obtenerTodos() {
        return codigos.listar();
    }

    public List<CodigoPostal> obtenerPorMunicipio(Long idMunicipio) {
        return codigos.listarPorMunicipio(idMunicipio);
    }

    /** 400 si el código no tiene 5 dígitos y 404 si no existe. */
    public CodigoPostal obtener(String codigoPostal) {
        String codigo = validarCodigo(codigoPostal);
        return codigos.buscar(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el código postal " + codigo));
    }

    /** 400 si un dato no es válido y 409 si el código ya está registrado. */
    public CodigoPostal crear(CodigoPostal datos) {
        if (datos == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        String codigo = validarCodigo(datos.getCodigoPostal());
        validarMunicipio(datos.getIdMunicipio());
        if (codigos.buscar(codigo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el código postal " + codigo);
        }
        return codigos.crear(codigo, datos.getIdMunicipio());
    }

    /** Cambia el municipio del código. 404 si no existe y 400 si el municipio no existe. */
    public CodigoPostal actualizar(String codigoPostal, Long idMunicipio) {
        String codigo = obtener(codigoPostal).getCodigoPostal();
        validarMunicipio(idMunicipio);
        codigos.actualizar(codigo, idMunicipio);
        return obtener(codigo);
    }

    /** 404 si no existe y 409 si hay colonias con ese código. */
    public void eliminar(String codigoPostal) {
        String codigo = obtener(codigoPostal).getCodigoPostal();
        try {
            codigos.eliminar(codigo);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el código postal: hay colonias registradas con él");
        }
    }

    private String validarCodigo(String codigoPostal) {
        String codigo = codigoPostal == null ? "" : codigoPostal.trim();
        if (!CINCO_DIGITOS.matcher(codigo).matches()) {
            throw error("codigoPostal debe tener 5 dígitos");
        }
        return codigo;
    }

    private void validarMunicipio(Long idMunicipio) {
        if (idMunicipio == null || !codigos.existeMunicipio(idMunicipio)) {
            throw error("El municipio seleccionado no existe");
        }
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
