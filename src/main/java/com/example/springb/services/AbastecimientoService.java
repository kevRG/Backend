package com.example.springb.services;

import com.example.springb.models.Abastecimiento;
import com.example.springb.repositories.AbastecimientoRepository;
import com.example.springb.repositories.FuenteAbastecimientoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Abastecimientos (tabla abastecimientos de Neon): litros que una fuente entregó a un depósito.
 * El responsable es el usuario que lo registra (sale del token). Los errores se lanzan como
 * ResponseStatusException para que respondan { "message": "..." }.
 */
@Service
public class AbastecimientoService {

    private final AbastecimientoRepository abastecimientos;
    private final FuenteAbastecimientoRepository fuentes;

    public AbastecimientoService(AbastecimientoRepository abastecimientos, FuenteAbastecimientoRepository fuentes) {
        this.abastecimientos = abastecimientos;
        this.fuentes = fuentes;
    }

    public List<Abastecimiento> obtenerTodos() {
        return abastecimientos.listar();
    }

    public List<Abastecimiento> obtenerPorDeposito(Long idDeposito) {
        return abastecimientos.listarPorDeposito(idDeposito);
    }

    public List<Abastecimiento> obtenerPorFuente(Long idFuente) {
        return abastecimientos.listarPorFuente(idFuente);
    }

    /** 404 si el abastecimiento no existe. */
    public Abastecimiento obtener(Long id) {
        return abastecimientos.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el abastecimiento con id " + id));
    }

    /**
     * Registra el abastecimiento a nombre de idResponsable (el id del usuario del token), con la
     * fecha y hora actuales si no se manda. 400 si un dato no es válido.
     */
    public Abastecimiento crear(Abastecimiento datos, Long idResponsable) {
        Abastecimiento nuevo = validar(datos);
        if (idResponsable == null || !abastecimientos.existeUsuario(idResponsable)) {
            throw error("El usuario responsable no existe");
        }
        nuevo.setIdUsuarioResponsable(idResponsable);
        if (nuevo.getFechaHora() == null) {
            nuevo.setFechaHora(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }
        return abastecimientos.crear(nuevo);
    }

    /** Corrige depósito, fuente, fecha, litros u observaciones. 404 si no existe y 400 si un dato no es válido. */
    public Abastecimiento actualizar(Long id, Abastecimiento datos) {
        Abastecimiento actual = obtener(id);
        Abastecimiento cambios = validar(datos);
        if (cambios.getFechaHora() == null) {
            cambios.setFechaHora(actual.getFechaHora());
        }
        abastecimientos.actualizar(id, cambios);
        return obtener(id);
    }

    /** 404 si no existe. */
    public void eliminar(Long id) {
        obtener(id);
        abastecimientos.eliminar(id);
    }

    private Abastecimiento validar(Abastecimiento d) {
        if (d == null) {
            throw error("El cuerpo de la petición es obligatorio");
        }
        if (d.getIdDeposito() == null || !abastecimientos.existeDeposito(d.getIdDeposito())) {
            throw error("El depósito seleccionado no existe");
        }
        if (d.getIdFuente() == null || fuentes.buscarPorId(d.getIdFuente()).isEmpty()) {
            throw error("La fuente seleccionada no existe");
        }
        if (d.getLitrosRecibidos() == null || d.getLitrosRecibidos() <= 0) {
            throw error("litrosRecibidos es obligatorio y debe ser mayor que 0");
        }
        if (d.getFechaHora() != null && d.getFechaHora().isAfter(LocalDateTime.now())) {
            throw error("fechaHora no puede ser futura");
        }
        if (d.getObservaciones() != null && d.getObservaciones().trim().length() > 255) {
            throw error("observaciones tiene máximo 255 caracteres");
        }
        String nota = d.getObservaciones() == null || d.getObservaciones().isBlank() ? null : d.getObservaciones().trim();
        Abastecimiento limpio = new Abastecimiento();
        limpio.setIdDeposito(d.getIdDeposito());
        limpio.setIdFuente(d.getIdFuente());
        limpio.setFechaHora(d.getFechaHora());
        limpio.setLitrosRecibidos(d.getLitrosRecibidos());
        limpio.setObservaciones(nota);
        return limpio;
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
