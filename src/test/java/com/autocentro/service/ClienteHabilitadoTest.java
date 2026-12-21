package com.autocentro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Producto;
import com.autocentro.entity.TipoCliente;
import com.autocentro.exception.ClienteInhabilitadoException;
import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;


@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class ClienteHabilitadoTest {

    @Autowired
    private ClienteService clienteService;
    @Autowired
    private VentaService ventaService;
    @Autowired
    private EstadoCuentaService estadoCuentaService;
    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;
    private Producto bateria;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30111222", "Ana", "Gomez", null, null, null);
        bateria = datos.producto("BAT-60", "Bateria 60Ah", "50000", 10, "Baterias", "Moura");
    }

    private ClienteRequest requestCliente(String dni, Boolean habilitado) {
        ClienteRequest request = new ClienteRequest(dni, "Ana", "Gomez", "3884111111",
                "ana@mail.com", "Jujuy", TipoCliente.PARTICULAR);
        request.setHabilitado(habilitado);
        return request;
    }

    // ---------- alta y modificacion ----------

    @Test
    void unClienteNuevoQuedaHabilitadoPorDefecto() {
        ClienteResponse respuesta = clienteService.registrar(requestCliente("40111222", null));

        assertTrue(respuesta.isHabilitado());
    }

    @Test
    void sePuedeRegistrarUnClienteYaInhabilitado() {
        ClienteResponse respuesta = clienteService.registrar(requestCliente("40111222", false));

        assertFalse(respuesta.isHabilitado());
        assertFalse(clienteService.buscarPorId(respuesta.getId()).orElseThrow().isHabilitado());
    }

    @Test
    void actualizarPuedeInhabilitarYVolverAHabilitar() {
        ClienteResponse inhabilitado = clienteService.actualizar(cliente.getId(),
                requestCliente("30111222", false));
        assertFalse(inhabilitado.isHabilitado());

        ClienteResponse habilitado = clienteService.actualizar(cliente.getId(),
                requestCliente("30111222", true));
        assertTrue(habilitado.isHabilitado());
    }

    @Test
    void actualizarSinIndicarHabilitadoNoCambiaElEstado() {
        clienteService.actualizar(cliente.getId(), requestCliente("30111222", false));

        ClienteResponse respuesta = clienteService.actualizar(cliente.getId(),
                requestCliente("30111222", null));

        assertFalse(respuesta.isHabilitado());
    }

    // ---------- ventas ----------

    @Test
    void unClienteInhabilitadoNoPuedeComprarDeContado() {
        clienteService.actualizar(cliente.getId(), requestCliente("30111222", false));

        ClienteInhabilitadoException error = assertThrows(ClienteInhabilitadoException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(cliente.getId(), item(bateria.getId(), 1))));

        assertTrue(error.getMessage().contains(cliente.getId().toString()));
        assertEquals(10, bateria.getStock());
        assertTrue(ventaService.historialDeCliente(cliente.getId()).isEmpty());
    }

    @Test
    void unClienteInhabilitadoNoPuedeComprarFinanciado() {
        clienteService.actualizar(cliente.getId(), requestCliente("30111222", false));

        assertThrows(ClienteInhabilitadoException.class,
                () -> ventaService.registrarVentaFinanciada(
                        pedido(cliente.getId(), item(bateria.getId(), 1))));

        assertEquals(10, bateria.getStock());
        assertTrue(ventaService.historialDeCliente(cliente.getId()).isEmpty());
    }

    @Test
    void unClienteRehabilitadoVuelveAPoderComprar() {
        clienteService.actualizar(cliente.getId(), requestCliente("30111222", false));
        assertThrows(ClienteInhabilitadoException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(cliente.getId(), item(bateria.getId(), 1))));

        clienteService.actualizar(cliente.getId(), requestCliente("30111222", true));
        VentaResponse venta = ventaService.registrarVentaContado(
                pedido(cliente.getId(), item(bateria.getId(), 2)));

        assertEquals(cliente.getId(), venta.getClienteId());
        assertEquals(8, bateria.getStock());
    }

    @Test
    void inhabilitarNoBorraNiOcultaLasVentasAnteriores() {
        ventaService.registrarVentaFinanciada(pedido(cliente.getId(), item(bateria.getId(), 1)));

        clienteService.actualizar(cliente.getId(), requestCliente("30111222", false));

        assertEquals(1, ventaService.historialDeCliente(cliente.getId()).size());
        assertEquals(1, estadoCuentaService.estadoDeCuenta(cliente.getId()).getVentas().size());
    }
}