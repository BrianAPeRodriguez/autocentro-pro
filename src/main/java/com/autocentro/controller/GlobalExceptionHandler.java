package com.autocentro.controller;

import com.autocentro.dto.response.ErrorResponse;
import com.autocentro.exception.ClienteInhabilitadoException;
import com.autocentro.exception.ClienteNoEncontradoException;
import com.autocentro.exception.DniCuitDuplicadoException;
import com.autocentro.exception.FaltanteStock;
import com.autocentro.exception.MercadoPagoException;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.exception.StockInsuficienteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

// Atrapa las excepciones de toda la API y siempre responde con el mismo JSON (ErrorResponse)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: no existe lo que se pidio
    @ExceptionHandler({RecursoNoEncontradoException.class, ClienteNoEncontradoException.class})
    public ResponseEntity<ErrorResponse> noEncontrado(RuntimeException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "No existe el recurso pedido");
    }

    // 409: choca con el estado actual del sistema
    @ExceptionHandler(DniCuitDuplicadoException.class)
    public ResponseEntity<ErrorResponse> duplicado(DniCuitDuplicadoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorResponse> stockInsuficiente(StockInsuficienteException e) {
        List<String> detalles = new ArrayList<>();
        for (FaltanteStock faltante : e.getFaltantes()) {
            detalles.add(faltante.getMensaje());
        }
        ErrorResponse error = new ErrorResponse("Stock insuficiente", detalles);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // por ejemplo: cobrar una cuota que no corresponde o ya pagada
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> estadoInvalido(IllegalStateException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ClienteInhabilitadoException.class)
    public ResponseEntity<ErrorResponse> clienteInhabilitado(ClienteInhabilitadoException e) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<ErrorResponse> pagoRechazado(PagoRechazadoException e) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integridad(DataIntegrityViolationException e) {
        return responder(HttpStatus.CONFLICT,
                "La operacion no se puede realizar: el dato ya existe o esta relacionado con otros registros");
    }

    // 400: la peticion viene mal armada
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException e) {
        List<String> detalles = new ArrayList<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            detalles.add(error.getDefaultMessage());
        }
        ErrorResponse response = new ErrorResponse("La peticion no es valida", detalles);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> argumentoInvalido(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion no es un JSON valido");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El valor del parametro '" + e.getName() + "' no es valido");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> parametroFaltante(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parametro '" + e.getParameterName() + "'");
    }

    // 502: la pasarela de Mercado Pago no respondio bien
    @ExceptionHandler(MercadoPagoException.class)
    public ResponseEntity<ErrorResponse> mercadoPago(MercadoPagoException e) {
        log.error("Error al comunicar con Mercado Pago: {}", e.getMessage());
        return responder(HttpStatus.BAD_GATEWAY, "No se pudo comunicar con Mercado Pago");
    }

    // 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Metodo HTTP no permitido para este recurso");
    }

    // 415 y 406
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> tipoNoSoportado(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "El tipo de contenido no esta soportado, usar application/json");
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> tipoNoAceptable(HttpMediaTypeNotAcceptableException e) {
        return responder(HttpStatus.NOT_ACCEPTABLE, "El formato de respuesta pedido no esta disponible");
    }

    // 500: cualquier otra cosa que no esperabamos
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> errorInesperado(Exception e) {
        log.error("Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorResponse(mensaje));
    }
}