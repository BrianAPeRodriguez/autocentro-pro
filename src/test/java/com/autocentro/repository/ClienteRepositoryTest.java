package com.autocentro.repository;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.TipoCliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @BeforeEach
    void cargarClientes() {
        clienteRepository.save(new Cliente("30111222", "Ana", "Gomez", "3884111111",
                "ana@mail.com", "Jujuy", TipoCliente.PARTICULAR));
        clienteRepository.save(new Cliente("30-71234567-8", "Transportes", "Del Norte SRL", "3884222222",
                "flota@norte.com", "Palpala", TipoCliente.FLOTA_CORPORATIVA));
    }

    @Test
    void buscaPorDniCuit() {
        Optional<Cliente> cliente = clienteRepository.findByDniCuit("30-71234567-8");

        assertTrue(cliente.isPresent());
        assertEquals("Transportes", cliente.get().getNombre());
        assertEquals(TipoCliente.FLOTA_CORPORATIVA, cliente.get().getTipoCliente());
    }

    @Test
    void noEncuentraUnDniQueNoExiste() {
        Optional<Cliente> cliente = clienteRepository.findByDniCuit("99999999");

        assertTrue(cliente.isEmpty());
    }

    @Test
    void buscaPorNombre() {
        List<Cliente> clientes = clienteRepository
                .findByNombreContainingIgnoreCaseOrApellidoRazonSocialContainingIgnoreCase("ana", "ana");

        assertEquals(1, clientes.size());
        assertEquals("30111222", clientes.get(0).getDniCuit());
    }

    @Test
    void buscaPorRazonSocial() {
        List<Cliente> clientes = clienteRepository
                .findByNombreContainingIgnoreCaseOrApellidoRazonSocialContainingIgnoreCase("norte", "norte");

        assertEquals(1, clientes.size());
        assertEquals("Transportes", clientes.get(0).getNombre());
    }

    @Test
    void alGuardarSeGeneraElUuid() {
        Cliente cliente = clienteRepository.save(new Cliente("20444555", "Luis", "Perez", null, null, null,
                TipoCliente.PARTICULAR));

        assertNotNull(cliente.getId());
    }
}