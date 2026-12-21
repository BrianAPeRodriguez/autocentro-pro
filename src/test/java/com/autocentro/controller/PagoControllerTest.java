package com.autocentro.controller;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.PagoResponse;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.service.PagoService;
import com.autocentro.service.mercadopago.MercadoPagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PagoControllerTest {

    private PagoService pagoService;
    private MercadoPagoService mercadoPagoService;
    private MockMvc mockMvc;
    private UUID ventaId;
    private UUID cuotaId;

    @BeforeEach
    void setUp() {
        pagoService = mock(PagoService.class);
        mercadoPagoService = mock(MercadoPagoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PagoController(pagoService, mercadoPagoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        ventaId = UUID.randomUUID();
        cuotaId = UUID.randomUUID();
    }

    @Test
    void cobraConTarjetaYDevuelveElPago() throws Exception {
        when(pagoService.cobrarConTarjeta(eq(ventaId), any(PagoTarjetaRequest.class)))
                .thenReturn(respuesta(MedioPago.TARJETA, "AUT-12345678"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroTarjeta": "4111111111111111",
                                  "titular": "Ana Gomez",
                                  "fechaVencimiento": "12/30",
                                  "cvv": "123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.medioPago").value("TARJETA"))
                .andExpect(jsonPath("$.codigoAutorizacion").value("AUT-12345678"))
                .andExpect(jsonPath("$.cuotaId").value(cuotaId.toString()));
    }

    @Test
    void cobraConBilleteraYDevuelveElPago() throws Exception {
        when(pagoService.cobrarConBilletera(eq(ventaId), any(PagoBilleteraRequest.class)))
                .thenReturn(respuesta(MedioPago.BILLETERA, "AUT-87654321"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "token": "TOKEN-ABC123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.medioPago").value("BILLETERA"))
                .andExpect(jsonPath("$.codigoAutorizacion").value("AUT-87654321"));
    }

    @Test
    void devuelve400SiLaTarjetaEsInvalida() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroTarjeta": "123",
                                  "titular": "Ana Gomez",
                                  "fechaVencimiento": "12/30",
                                  "cvv": "12"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La peticion no es valida"))
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void devuelve422SiLaPasarelaRechazaElPago() throws Exception {
        when(pagoService.cobrarConTarjeta(eq(ventaId), any(PagoTarjetaRequest.class)))
                .thenThrow(new PagoRechazadoException("La tarjeta fue rechazada"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroTarjeta": "4111111111111110",
                                  "titular": "Ana Gomez",
                                  "fechaVencimiento": "12/30",
                                  "cvv": "123"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value("La tarjeta fue rechazada"));
    }

    private PagoResponse respuesta(MedioPago medioPago, String codigoAutorizacion) {
        PagoResponse response = new PagoResponse();
        response.setVentaId(ventaId);
        response.setCuotaId(cuotaId);
        response.setNumeroCuota(1);
        response.setMedioPago(medioPago);
        response.setMonto(new BigDecimal("100.00"));
        response.setCodigoAutorizacion(codigoAutorizacion);
        response.setMensaje("Pago aprobado");
        response.setAprobado(true);
        return response;
    }
}
