package com.autocentro.controller;

import com.autocentro.dto.response.ErrorResponse;
import com.autocentro.exception.ClienteInhabilitadoException;
import com.autocentro.exception.ClienteNoEncontradoException;
import com.autocentro.exception.DniCuitDuplicadoException;
import com.autocentro.exception.MercadoPagoException;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.exception.StockInsuficienteException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Prueba cada handler directamente, sin levantar Spring
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void clienteNoEncontradoDevuelve404() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.noEncontrado(new ClienteNoEncontradoException("No existe un cliente con id 1"));

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals("No existe un cliente con id 1", respuesta.getBody().getMensaje());
    }

    @Test
    void recursoNoEncontradoDevuelve404() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.noEncontrado(new RecursoNoEncontradoException("Cuota", UUID.randomUUID()));

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().getMensaje().contains("Cuota"));
    }

    @Test
    void dniDuplicadoDevuelve409() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.duplicado(new DniCuitDuplicadoException("Ya existe un cliente con DNI/CUIT 30111222"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().getMensaje().contains("30111222"));
    }

    @Test
    void stockInsuficienteDevuelve409ConElDetalleDeLoQueFalta() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.stockInsuficiente(new StockInsuficienteException("Bateria 60Ah", 8, 11));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        assertEquals("Stock insuficiente", respuesta.getBody().getMensaje());
        assertEquals(1, respuesta.getBody().getDetalles().size());
        assertTrue(respuesta.getBody().getDetalles().get(0).contains("Bateria 60Ah"));
    }

    @Test
    void estadoInvalidoDevuelve409() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.estadoInvalido(new IllegalStateException("No hay cuotas pendientes para cobrar"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        assertEquals("No hay cuotas pendientes para cobrar", respuesta.getBody().getMensaje());
    }

    @Test
    void violacionDeIntegridadDevuelve409() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.integridad(new DataIntegrityViolationException("fk"));

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody().getMensaje());
    }

    @Test
    void clienteInhabilitadoDevuelve422() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.clienteInhabilitado(new ClienteInhabilitadoException("El cliente esta inhabilitado"));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, respuesta.getStatusCode());
        assertEquals("El cliente esta inhabilitado", respuesta.getBody().getMensaje());
    }

    @Test
    void pagoRechazadoDevuelve422() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.pagoRechazado(new PagoRechazadoException("Tarjeta rechazada por la pasarela"));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, respuesta.getStatusCode());
        assertEquals("Tarjeta rechazada por la pasarela", respuesta.getBody().getMensaje());
    }

    @Test
    void mercadoPagoDevuelve502SinExponerElDetalleInterno() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.mercadoPago(new MercadoPagoException("detalle interno de la pasarela"));

        assertEquals(HttpStatus.BAD_GATEWAY, respuesta.getStatusCode());
        assertEquals("No se pudo comunicar con Mercado Pago", respuesta.getBody().getMensaje());
    }

    @Test
    void argumentoInvalidoDevuelve400() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.argumentoInvalido(new IllegalArgumentException("El nombre es obligatorio"));

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("El nombre es obligatorio", respuesta.getBody().getMensaje());
    }

    @Test
    void errorInesperadoDevuelve500SinMostrarElDetalleInterno() {
        ResponseEntity<ErrorResponse> respuesta =
                handler.errorInesperado(new RuntimeException("clave secreta de la base"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, respuesta.getStatusCode());
        assertEquals("Error interno del servidor", respuesta.getBody().getMensaje());
    }
}