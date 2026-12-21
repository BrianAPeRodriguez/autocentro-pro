package com.autocentro.controller;

import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.Producto;
import com.autocentro.repository.CuotaRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private VentaService ventaService;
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
    void cobraLaCuotaPorApiConTarjeta() throws Exception {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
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
                .andExpect(jsonPath("$.cuotaId").value(cuotaId.toString()))
                .andExpect(jsonPath("$.numeroCuota").value(1));

        Cuota cuota = cuotaRepository.findById(cuotaId).orElseThrow();
        assertEquals(EstadoCuota.PAGADA, cuota.getEstado());
    }

    @Test
    void noCobraLaCuotaSiLaPasarelaRechazaPorApi() throws Exception {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        UUID cuotaId = venta.getCuotas().get(0).getId();

        mockMvc.perform(post("/ventas/{ventaId}/cobros/tarjeta", venta.getId())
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

        Cuota cuota = cuotaRepository.findById(cuotaId).orElseThrow();
        assertEquals(EstadoCuota.ADEUDADA, cuota.getEstado());
    }
}
