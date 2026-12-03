package com.example.springb.errors;

import com.example.springb.dto.Mensaje;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Todos los errores de la API responden { "message": "..." } con su código. */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Mensaje> manejar(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new Mensaje(e.getReason()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Mensaje> jsonInvalido() {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Mensaje> datosInvalidos(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    /** Por ejemplo, /api/colonias/abc cuando se espera un número. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Mensaje> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El valor de " + e.getName() + " no es válido");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Mensaje> rutaInexistente() {
        return responder(HttpStatus.NOT_FOUND, "La ruta no existe");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Mensaje> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "La ruta no acepta el método " + e.getMethod());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Mensaje> tipoNoSoportado() {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El cuerpo debe enviarse como application/json");
    }

    /** Cualquier otro error: el detalle se queda en la consola y no se manda al cliente. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Mensaje> errorInesperado(Exception e) {
        log.error("Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error en el servidor");
    }

    private ResponseEntity<Mensaje> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new Mensaje(mensaje));
    }
}
