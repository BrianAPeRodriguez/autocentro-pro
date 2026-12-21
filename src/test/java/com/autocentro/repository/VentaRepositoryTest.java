package com.autocentro.repository;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.TipoCliente;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class VentaRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private VentaRepository ventaRepository;

    private Cliente ana;
    private Cliente empresa;

    @BeforeEach
    void cargarClientes() {
        ana = clienteRepository.save(new Cliente("30111222", "Ana", "Gomez", null, null, null,
                TipoCliente.PARTICULAR));
        empresa = clienteRepository.save(new Cliente("30-71234567-8", "Transportes", "Del Norte SRL",
                null, null, null, TipoCliente.FLOTA_CORPORATIVA));
    }

    private Venta guardarVenta(Cliente cliente, TipoVenta tipo, LocalDateTime fecha) {
        String codigo = UUID.randomUUID().toString();
        Venta venta = new Venta(codigo, fecha, cliente, tipo, BigDecimal.ZERO, BigDecimal.ZERO);
        venta.setFechaRegistro(fecha);
        venta.setTotal(new BigDecimal("1000"));
        return ventaRepository.save(venta);
    }

    @Test
    void historialDeUnClienteDeLaMasNuevaALaMasVieja() {
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 9, 1, 10, 0));
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 10, 1, 10, 0));
        guardarVenta(empresa, TipoVenta.CONTADO, LocalDateTime.of(2026, 10, 2, 10, 0));

        List<Venta> historial = ventaRepository.findByClienteIdOrderByFechaRegistroDesc(ana.getId());

        assertEquals(2, historial.size());
        assertEquals(LocalDate.of(2026, 10, 1), historial.get(0).getFechaRegistro().toLocalDate());
        assertEquals(LocalDate.of(2026, 9, 1), historial.get(1).getFechaRegistro().toLocalDate());
    }

    @Test
    void filtraVentasPorRangoDeFechas() {
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 9, 15, 10, 0));
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 10, 10, 10, 0));
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 11, 5, 10, 0));

        List<Venta> deOctubre = ventaRepository.findByFechaRegistroBetween(
                LocalDateTime.of(2026, 10, 1, 0, 0), LocalDateTime.of(2026, 10, 31, 23, 59));

        assertEquals(1, deOctubre.size());
        assertEquals(10, deOctubre.get(0).getFechaRegistro().getDayOfMonth());
    }

    @Test
    void filtraVentasPorModalidadDePago() {
        guardarVenta(ana, TipoVenta.CONTADO, LocalDateTime.of(2026, 10, 1, 10, 0));
        guardarVenta(ana, TipoVenta.AHORA_12, LocalDateTime.of(2026, 10, 2, 10, 0));
        guardarVenta(empresa, TipoVenta.AHORA_12, LocalDateTime.of(2026, 10, 3, 10, 0));

        assertEquals(1, ventaRepository.findByTipoVenta(TipoVenta.CONTADO).size());
        assertEquals(2, ventaRepository.findByTipoVenta(TipoVenta.AHORA_12).size());
    }
}