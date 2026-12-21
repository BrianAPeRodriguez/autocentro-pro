package com.autocentro.controller;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.Producto;
import com.autocentro.service.DatosDePrueba;
import com.autocentro.service.VentaService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DatosDePrueba datos;
    @Autowired
    private VentaService ventaService;

    // arma el JSON de un cliente
    private String json(String dni, String nombre, String telefono) {
        return "{\"dniCuit\":\"" + dni + "\",\"nombre\":\"" + nombre + "\","
                + "\"apellidoRazonSocial\":\"Gomez\",\"telefono\":\"" + telefono + "\","
                + "\"email\":\"ana@mail.com\",\"direccion\":\"Jujuy\",\"tipoCliente\":\"PARTICULAR\"}";
    }

    // crea un cliente por la API y devuelve su id
    private String crearCliente(String dni, String nombre) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dni, nombre, "3884111111")))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
    }

    // ---------- alta ----------

    @Test
    void crearClienteDevuelve201ConLosDatos() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "Ana", "3884111111")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.dniCuit").value("30111222"))
                .andExpect(jsonPath("$.tipoCliente").value("PARTICULAR"));
    }

    @Test
    void elClienteNuevoQuedaHabilitadoPorDefecto() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "Ana", "3884111111")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habilitado").value(true));
    }

    @Test
    void sePuedeCrearUnClienteInhabilitado() throws Exception {
        String cuerpo = "{\"dniCuit\":\"30111222\",\"nombre\":\"Ana\",\"tipoCliente\":\"PARTICULAR\","
                + "\"habilitado\":false}";

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habilitado").value(false));
    }

    @Test
    void dniRepetidoDevuelve409() throws Exception {
        crearCliente("30111222", "Ana");

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "Otra", "3884000000")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("30111222")));
    }

    @Test
    void clienteSinNombreDevuelve400() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "", "3884111111")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El nombre es obligatorio"));
    }

    @Test
    void jsonMalformadoDevuelve400() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void tipoDeContenidoIncorrectoDevuelve415() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.mensaje").value(containsString("application/json")));
    }

    // ---------- consulta ----------

    @Test
    void buscarPorIdDevuelveElCliente() throws Exception {
        String id = crearCliente("30111222", "Ana");

        mockMvc.perform(get("/clientes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nombre").value("Ana"));
    }

    @Test
    void buscarClienteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/clientes/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void idConFormatoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/clientes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("id")));
    }

    @Test
    void buscarPorTextoFiltraPorNombre() throws Exception {
        crearCliente("30111222", "Zulema");
        crearCliente("30333444", "Ana");

        mockMvc.perform(get("/clientes").param("texto", "zulema"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Zulema"));
    }

    @Test
    void listarDevuelveLosClientes() throws Exception {
        crearCliente("30111222", "Ana");

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNotEmpty());
    }

    // ---------- modificacion ----------

    @Test
    void actualizarCambiaLosDatosDeContacto() throws Exception {
        String id = crearCliente("30111222", "Ana");

        mockMvc.perform(put("/clientes/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "Ana", "3884999999")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefono").value("3884999999"));

        mockMvc.perform(get("/clientes/" + id))
                .andExpect(jsonPath("$.telefono").value("3884999999"));
    }

    @Test
    void actualizarClienteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(put("/clientes/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("30111222", "Ana", "3884111111")))
                .andExpect(status().isNotFound());
    }

    // ---------- baja ----------

    @Test
    void eliminarDevuelve204YElClienteYaNoExiste() throws Exception {
        String id = crearCliente("30111222", "Ana");

        mockMvc.perform(delete("/clientes/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/clientes/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarClienteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(delete("/clientes/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    // ---------- errores generales ----------

    @Test
    void metodoNoPermitidoDevuelve405() throws Exception {
        String id = crearCliente("30111222", "Ana");

        mockMvc.perform(patch("/clientes/" + id))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void rutaInexistenteDevuelve404ConElMismoFormatoDeError() throws Exception {
        mockMvc.perform(get("/esta-ruta-no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    // ---------- estado de cuenta ----------

    @Test
    void estadoDeCuentaDeUnClienteSinVentasEstaVacio() throws Exception {
        String id = crearCliente("30111222", "Ana");

        mockMvc.perform(get("/clientes/" + id + "/estado-cuenta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(id))
                .andExpect(jsonPath("$.saldoPendiente").value(0.0))
                .andExpect(jsonPath("$.ventas", hasSize(0)))
                .andExpect(jsonPath("$.cuotasPendientes", hasSize(0)));
    }

    @Test
    void estadoDeCuentaDeUnClienteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/clientes/" + UUID.randomUUID() + "/estado-cuenta"))
                .andExpect(status().isNotFound());
    }

    @Test
    void estadoDeCuentaIncluyeVentasYCuotas() throws Exception {
        Cliente cliente = datos.cliente("30555666", "Luis", "Perez", null, null, null);
        Producto bateria = datos.producto("BAT-60", "Bateria 60Ah", "1000", 10, "Baterias", "Moura");
        ventaService.registrarVentaFinanciada(pedido(cliente.getId(), item(bateria.getId(), 1)));

        mockMvc.perform(get("/clientes/" + cliente.getId() + "/estado-cuenta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ventas", hasSize(1)))
                .andExpect(jsonPath("$.ventas[0].cuotas", hasSize(12)))
                .andExpect(jsonPath("$.cuotasPendientes", hasSize(12)))
                .andExpect(jsonPath("$.cuotasPagadas", hasSize(0)))
                .andExpect(jsonPath("$.saldoPendiente").value(1200.0));   // 1000 + 20% de recargo
    }
}