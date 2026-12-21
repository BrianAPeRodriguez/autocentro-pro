package com.autocentro.controller;

import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.Producto;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.DatosDePrueba;
import com.autocentro.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagoApiCobrosTest {

    private static final String TARJETA_OK = """
            {
              "numeroTarjeta": "4111111111111111",
              "titular": "Ana Gomez",
              "fechaVencimiento": "12/30",
              "cvv": "123"
            }
            """;
    private static final String TARJETA_CVV_INVALIDO = """
            {
              "numeroTarjeta": "4111111111111111",
              "titular": "Ana Gomez",
              "fechaVencimiento": "12/30",
              "cvv": "12"
            }
            """;
    private static final String BILLETERA_OK = "{ \"token\": \"TOKEN-ABC123\" }";
    private static final String BILLETERA_RECHAZADA = "{ \"token\": \"TOKEN-ABC120\" }";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private VentaService ventaService;
    @Autowired
    private VentaRepository ventaRepository;
    @Autowired
    private CuotaRepository cuotaRepository;
    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;
    private Producto neumatico;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30111222", "Ana", "Gomez", null, null, null);
        neumatico = datos.producto("NEU-205", "Neumatico 205/55", "100000", 20, "Neumaticos", "Pirelli");
    }

    

    @Test
    void cobraLaCuotaPorApiConBilletera() throws Exception {
        VentaResponse venta = ventaFinanciada();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.medioPago").value("BILLETERA"))
                .andExpect(jsonPath("$.cuotaId").value(cuotaId.toString()))
                .andExpect(jsonPath("$.numeroCuota").value(1))
                .andExpect(jsonPath("$.monto").isNumber())
                .andExpect(jsonPath("$.codigoAutorizacion").isString());

        assertEquals(EstadoCuota.PAGADA, estadoCuota(cuotaId));
    }

    @Test
    void noCobraLaCuotaSiLaBilleteraRechazaPorApi() throws Exception {
        VentaResponse venta = ventaFinanciada();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_RECHAZADA))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value("La billetera rechazo el pago"));

        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(cuotaId));
        assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
    }



    @Test
    void unaTarjetaConCvvInvalidoDevuelve400YNoCobraLaCuota() throws Exception {
        VentaResponse venta = ventaFinanciada();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_CVV_INVALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La peticion no es valida"));

        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(cuotaId));
    }


    @Test
    void laVentaDeContadoSeCobraPorApiYQuedaCerrada() throws Exception {
        VentaResponse venta = ventaContado();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.numeroCuota").value(1));

        assertEquals(EstadoCuota.PAGADA, estadoCuota(cuotaId));
        assertEquals(EstadoVenta.CERRADA, estadoVenta(venta.getId()));
    }

    @Test
    void laVentaCobradaApareceEnElFiltroPorEstadoCerrada() throws Exception {
        VentaResponse cobrada = ventaContado();
        ventaContado();
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", cobrada.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isOk());

        mockMvc.perform(get("/ventas")
                        .param("clienteId", cliente.getId().toString())
                        .param("estado", "CERRADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(cobrada.getId().toString()));

        mockMvc.perform(get("/ventas")
                        .param("clienteId", cliente.getId().toString())
                        .param("estado", "ABIERTA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void cobrarUnaVentaYaSaldadaDevuelve409() throws Exception {
        VentaResponse venta = ventaContado();
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isOk());

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No hay cuotas pendientes para cobrar"));
    }



    @Test
    void losCobrosPorApiPaganLasCuotasEnOrden() throws Exception {
        VentaResponse venta = ventaFinanciada();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCuota").value(1));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", venta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCuota").value(2));

        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(0).getId()));
        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(1).getId()));
        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(venta.getCuotas().get(2).getId()));
        assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
    }

    

    @Test
    void cobrarUnaVentaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TARJETA_OK))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/ventas/{ventaId}/cobros/billetera", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BILLETERA_OK))
                .andExpect(status().isNotFound());
    }



    private VentaResponse ventaContado() {
        return ventaService.registrarVentaContado(pedido(cliente.getId(), item(neumatico.getId(), 1)));
    }

    private VentaResponse ventaFinanciada() {
        return ventaService.registrarVentaFinanciada(pedido(cliente.getId(), item(neumatico.getId(), 1)));
    }

    private EstadoCuota estadoCuota(UUID cuotaId) {
        return cuotaRepository.findById(cuotaId).orElseThrow().getEstado();
    }

    private EstadoVenta estadoVenta(UUID ventaId) {
        return ventaRepository.findById(ventaId).orElseThrow().getEstadoVenta();
    }
}