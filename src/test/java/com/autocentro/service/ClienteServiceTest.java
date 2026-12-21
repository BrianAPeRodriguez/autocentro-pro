package com.autocentro.service;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;
import com.autocentro.entity.TipoCliente;
import com.autocentro.exception.ClienteNoEncontradoException;
import com.autocentro.exception.DniCuitDuplicadoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class ClienteServiceTest {

    @Autowired
    private ClienteService clienteService;

    private ClienteRequest pedido(String dni, String nombre) {
        return new ClienteRequest(dni, nombre, "Gomez", "3884111111", "a@mail.com", "Jujuy",
                TipoCliente.PARTICULAR);
    }

    @Test
    void registraUnClienteYDevuelveSusDatos() {
        ClienteResponse respuesta = clienteService.registrar(pedido("30111222", "Ana"));

        assertNotNull(respuesta.getId());
        assertEquals("30111222", respuesta.getDniCuit());
        assertEquals("Ana", respuesta.getNombre());
        assertEquals(TipoCliente.PARTICULAR, respuesta.getTipoCliente());
        assertTrue(respuesta.isHabilitado());
    }

    @Test
    void noPermiteDniCuitDuplicado() {
        clienteService.registrar(pedido("30111222", "Ana"));

        assertThrows(DniCuitDuplicadoException.class,
                () -> clienteService.registrar(pedido("30111222", "Otra")));
    }

    @Test
    void exigeDniNombreYTipo() {
        assertThrows(IllegalArgumentException.class, () -> clienteService.registrar(pedido(" ", "Ana")));
        assertThrows(IllegalArgumentException.class, () -> clienteService.registrar(pedido("1", "")));
        assertThrows(IllegalArgumentException.class, () -> clienteService.registrar(
                new ClienteRequest("2", "Ana", "G", null, null, null, null)));
    }

    @Test
    void actualizaLosDatos() {
        UUID id = clienteService.registrar(pedido("30111222", "Ana")).getId();

        ClienteResponse actualizado = clienteService.actualizar(id, pedido("30111222", "Anita"));

        assertEquals("Anita", actualizado.getNombre());
        assertEquals("Anita", clienteService.buscarPorId(id).get().getNombre());
    }

    @Test
    void actualizaLaHabilitacionDelCliente() {
        UUID id = clienteService.registrar(pedido("30111222", "Ana")).getId();
        ClienteRequest request = pedido("30111222", "Ana");
        request.setHabilitado(false);

        ClienteResponse actualizado = clienteService.actualizar(id, request);

        assertFalse(actualizado.isHabilitado());
        assertFalse(clienteService.buscarPorId(id).get().isHabilitado());
    }

    @Test
    void actualizarPuedeConservarSuPropioDni() {
        UUID id = clienteService.registrar(pedido("30111222", "Ana")).getId();

        clienteService.actualizar(id, pedido("30111222", "Ana"));

        assertEquals("Ana", clienteService.buscarPorId(id).get().getNombre());
    }

    @Test
    void noPuedeActualizarConElDniDeOtroCliente() {
        clienteService.registrar(pedido("30111222", "Ana"));
        UUID id = clienteService.registrar(pedido("30333444", "Luis")).getId();

        assertThrows(DniCuitDuplicadoException.class,
                () -> clienteService.actualizar(id, pedido("30111222", "Luis")));
    }

    @Test
    void buscaPorDniYPorNombre() {
        clienteService.registrar(pedido("30111222", "Ana"));

        assertTrue(clienteService.buscarPorDniCuit("30111222").isPresent());
        assertTrue(clienteService.buscarPorDniCuit("999").isEmpty());
        assertEquals(1, clienteService.buscarPorNombreORazonSocial("an").size());
    }

    @Test
    void eliminaUnClienteYFallaSiNoExiste() {
        UUID id = clienteService.registrar(pedido("30111222", "Ana")).getId();

        clienteService.eliminar(id);

        assertTrue(clienteService.buscarPorId(id).isEmpty());
        assertThrows(ClienteNoEncontradoException.class, () -> clienteService.eliminar(id));
    }
}