package com.example.springb.services;

import com.example.springb.dto.CreateDepositoDTO;
import com.example.springb.models.Deposito;
import com.example.springb.repositories.DepositoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de los depósitos. Los datos se guardan en la tabla depositos de Neon (DepositoRepository).
 * Los errores se lanzan como ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class DepositoService {

    private static final String ESTADO_INICIAL = "operativo";

    private final DepositoRepository depositos;

    public DepositoService(DepositoRepository depositos) {
        this.depositos = depositos;
    }

    public List<Deposito> obtenerTodos() {
        return depositos.listar();
    }

    public Optional<Deposito> obtenerPorId(Long id) {
        return depositos.buscarPorId(id);
    }

    /** Igual que obtenerPorId, pero responde 404 si el depósito no existe. */
    public Deposito obtener(Long id) {
        return depositos.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el depósito con id " + id));
    }

    /** Registra el depósito sin red ni colonia. */
    public Deposito crear(CreateDepositoDTO dto) {
        return crear(dto, null, null);
    }

    /**
     * Registra el depósito. idRed e idColonia son opcionales, pero si se mandan deben ir juntos
     * y la red debe abastecer a esa colonia (tabla redes_colonias). 400 si un dato no es válido.
     */
    public Deposito crear(CreateDepositoDTO dto, Long idRed, Long idColonia) {
        Deposito nuevo = armar(dto, idRed, idColonia);
        if (nuevo.getFechaInstalacion() == null) {
            nuevo.setFechaInstalacion(LocalDate.now());
        }
        if (nuevo.getEstado() == null) {
            nuevo.setEstado(ESTADO_INICIAL);
        }
        return depositos.crear(nuevo);
    }

    /** Cambia los datos conservando la red y la colonia actuales. 404 si no existe y 400 si un dato no es válido. */
    public Deposito actualizar(Long id, CreateDepositoDTO dto) {
        Deposito actual = obtener(id);
        return actualizar(id, dto, actual.getIdRed(), actual.getIdColonia());
    }

    /** Cambia los datos, la red y la colonia. 404 si no existe y 400 si un dato no es válido. */
    public Deposito actualizar(Long id, CreateDepositoDTO dto, Long idRed, Long idColonia) {
        Deposito actual = obtener(id);
        Deposito cambios = armar(dto, idRed, idColonia);
        if (cambios.getFechaInstalacion() == null) {
            cambios.setFechaInstalacion(actual.getFechaInstalacion());
        }
        if (cambios.getEstado() == null) {
            cambios.setEstado(actual.getEstado());
        }
        depositos.actualizar(id, cambios);
        return obtener(id);
    }

    /** Borra el depósito. 404 si no existe y 409 si tiene sensores, abastecimientos o mantenimientos. */
    public void eliminar(Long id) {
        obtener(id);
        try {
            depositos.eliminar(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el depósito: tiene sensores, abastecimientos o mantenimientos relacionados");
        }
    }

    /** Valida los datos y arma el depósito (sin id). */
    private Deposito armar(CreateDepositoDTO dto, Long idRed, Long idColonia) {
        if (dto == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (estaVacio(dto.getNombreDeposito()) || dto.getNombreDeposito().trim().length() > 100) {
            throw error("nombreDeposito es obligatorio y tiene máximo 100 caracteres");
        }
        if (dto.getCapacidadLitros() == null || dto.getCapacidadLitros() <= 0) {
            throw error("capacidadLitros es obligatoria y debe ser mayor que 0");
        }
        if (dto.getNivelActualLitros() == null || dto.getNivelActualLitros() < 0) {
            throw error("nivelActualLitros es obligatorio y no puede ser negativo");
        }
        if (dto.getNivelActualLitros() > dto.getCapacidadLitros()) {
            throw error("nivelActualLitros no puede ser mayor que capacidadLitros");
        }
        if (dto.getTipoDeposito() != null && dto.getTipoDeposito().trim().length() > 50) {
            throw error("tipoDeposito tiene máximo 50 caracteres");
        }
        if (dto.getUbicacion() != null && dto.getUbicacion().trim().length() > 255) {
            throw error("ubicacion tiene máximo 255 caracteres");
        }
        if (dto.getFechaInstalacion() != null && dto.getFechaInstalacion().isAfter(LocalDate.now())) {
            throw error("fechaInstalacion no puede ser futura");
        }
        if (dto.getEstado() != null && dto.getEstado().trim().length() > 20) {
            throw error("estado tiene máximo 20 caracteres");
        }
        if ((idRed == null) != (idColonia == null)) {
            throw error("idRed e idColonia se mandan juntos");
        }
        if (idRed != null && !depositos.existeRedColonia(idRed, idColonia)) {
            throw error("La red " + idRed + " no abastece a la colonia " + idColonia);
        }
        return new Deposito(null, idRed, idColonia, null, dto.getNombreDeposito().trim(),
                dto.getCapacidadLitros(), dto.getNivelActualLitros(), limpiar(dto.getTipoDeposito()),
                limpiar(dto.getUbicacion()), dto.getFechaInstalacion(), limpiar(dto.getEstado()));
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private String limpiar(String texto) {
        return estaVacio(texto) ? null : texto.trim();
    }
}