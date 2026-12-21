package com.autocentro.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.Producto;
import com.autocentro.service.DatosDePrueba;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClienteInhabilitadoApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;
    private Producto bateria;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30111222", "Ana", "Gomez", null, null, null);
        bateria = datos.producto("BAT-60", "Bateria 60Ah", "50000", 10, "Baterias", "Moura");
    }

    @Test
    void elAltaDeClienteDevuelveHabilitadoPorDefecto() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente("40111222", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habilitado").value(true));
    }

    @Test
    void elAltaDeClientePermiteRegistrarloInhabilitado() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente("40111222", false)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habilitado").value(false));
    }

    @Test
    void sePuedeInhabilitarUnClienteConPutYConsultarloConGet() throws Exception {
        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente("30111222", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habilitado").value(false));

        mockMvc.perform(get("/clientes/{id}", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habilitado").value(false));
    }

    @Test
    void ventaDeContadoDeClienteInhabilitadoDevuelve422() throws Exception {
        inhabilitar();

        mockMvc.perform(post("/ventas/contado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVenta(1)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value(containsString("inhabilitado")))
                .andExpect(jsonPath("$.mensaje").value(containsString(cliente.getId().toString())));
    }

    @Test
    void ventaFinanciadaDeClienteInhabilitadoDevuelve422() throws Exception {
        inhabilitar();

        mockMvc.perform(post("/ventas/financiada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVenta(1)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value(containsString("inhabilitado")));
    }

    @Test
    void laVentaRechazadaNoDescuentaStock() throws Exception {
        inhabilitar();

        mockMvc.perform(post("/ventas/contado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVenta(3)))
                .andExpect(status().isUnprocessableEntity());

        assertEquals(10, bateria.getStock());
    }

    @Test
    void alRehabilitarAlClienteLaVentaSeRegistra() throws Exception {
        inhabilitar();
        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente("30111222", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habilitado").value(true));

        mockMvc.perform(post("/ventas/contado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVenta(1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(cliente.getId().toString()));
    }

    @Test
    void unClienteInexistenteSigueDando404() throws Exception {
        mockMvc.perform(post("/ventas/contado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": "%s",
                                  "items": [ { "itemId": "%s", "cantidad": 1 } ]
                                }
                                """.formatted(java.util.UUID.randomUUID(), bateria.getId())))
                .andExpect(status().isNotFound());
    }

    private void inhabilitar() throws Exception {
        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente("30111222", false)))
                .andExpect(status().isOk());
    }

    private String jsonCliente(String dni, Boolean habilitado) {
        String campoHabilitado = habilitado == null ? "" : ", \"habilitado\": " + habilitado;
        return """
                {
                  "dniCuit": "%s",
                  "nombre": "Ana",
                  "apellidoRazonSocial": "Gomez",
                  "telefono": "3884111111",
                  "email": "ana@mail.com",
                  "direccion": "Jujuy",
                  "tipoCliente": "PARTICULAR"%s
                }
                """.formatted(dni, campoHabilitado);
    }

    private String jsonVenta(int cantidad) {
        return """
                {
                  "clienteId": "%s",
                  "items": [ { "itemId": "%s", "cantidad": %d } ]
                }
                """.formatted(cliente.getId(), bateria.getId(), cantidad);
    }
}