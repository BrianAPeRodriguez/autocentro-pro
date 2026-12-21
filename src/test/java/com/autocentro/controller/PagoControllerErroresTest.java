package com.autocentro.controller;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.service.PagoService;
import com.autocentro.service.mercadopago.MercadoPagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PagoControllerErroresTest {

    private static final String TARJETA_VALIDA = """
            {
              "numeroTarjeta": "4111111111111111",
              "titular": "Ana Gomez",
              "fechaVencimiento": "12/30",
              "cvv": "123"
            }
            """;
    private static final String BILLETERA_VALIDA = """
            { "token": "TOKEN-ABC123" }
            """;

    private PagoService pagoService;
    private MercadoPagoService mercadoPagoService;
    private MockMvc mockMvc;
    private UUID ventaId;

    @BeforeEach
    void setUp() {
        pagoService = mock(PagoService.class);
        mercadoPagoService = mock(MercadoPagoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PagoController(pagoService, mercadoPagoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        ventaId = UUID.randomUUID();
    }

   
    @Test
    void devuelve422SiLaBilleteraRechazaElPago() throws Exception {
        when(pagoService.cobrarConBilletera(eq(ventaId), any(PagoBilleteraRequest.class)))
                .thenThrow(new PagoRechazadoException("La billetera rechazo el pago"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"token\": \"TOKEN-ABC120\" }"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value("La billetera rechazo el pago"));
    }

    // ---------- 400: la peticion viene mal armada ----------

    @Test
    void devuelve400SiFaltaElTokenDeLaBilletera() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"token\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La peticion no es valida"))
                .andExpect(jsonPath("$.detalles", hasItem("El token de la billetera es obligatorio")));

        verifyNoInteractions(pagoService);
    }

    @Test
    void devuelve400SiLaBilleteraLlegaSinCampos() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles").isArray());

        verifyNoInteractions(pagoService);
    }

    @Test
    void devuelve400SiFaltaElCvvDeLaTarjeta() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroTarjeta": "4111111111111111",
                                  "titular": "Ana Gomez",
                                  "fechaVencimiento": "12/30"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles", hasItem("El CVV es obligatorio")));

        verifyNoInteractions(pagoService);
    }

    @Test
    void devuelve400SiElJsonEstaMalFormado() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la peticion no es un JSON valido"));

        verifyNoInteractions(pagoService);
    }

    @Test
    void devuelve400SiElIdDeVentaNoEsUnUuid() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", "no-es-un-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_VALIDA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("no es valido")));

        verifyNoInteractions(pagoService);
    }

    @Test
    void devuelve400SiElServicioNoSoportaElMedioDePago() throws Exception {
        when(pagoService.cobrarConBilletera(eq(ventaId), any(PagoBilleteraRequest.class)))
                .thenThrow(new IllegalArgumentException("El medio de pago no esta soportado"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_VALIDA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El medio de pago no esta soportado"));
    }



    @Test
    void devuelve404SiLaVentaNoExiste() throws Exception {
        when(pagoService.cobrarConTarjeta(eq(ventaId), any(PagoTarjetaRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Venta", ventaId));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value(containsString(ventaId.toString())));
    }

    // ---------- 409 ----------

    @Test
    void devuelve409SiLaVentaNoTieneCuotasPendientes() throws Exception {
        when(pagoService.cobrarConTarjeta(eq(ventaId), any(PagoTarjetaRequest.class)))
                .thenThrow(new IllegalStateException("No hay cuotas pendientes para cobrar"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_VALIDA))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No hay cuotas pendientes para cobrar"));
    }



    @Test
    void devuelve415SiElContenidoNoEsJson() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", ventaId)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void devuelve500SinFiltrarElDetalleSiFallaAlgoInesperado() throws Exception {
        when(pagoService.cobrarConBilletera(eq(ventaId), any(PagoBilleteraRequest.class)))
                .thenThrow(new RuntimeException("detalle interno que no debe verse"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", ventaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_VALIDA))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensaje").value("Error interno del servidor"));
    }
}