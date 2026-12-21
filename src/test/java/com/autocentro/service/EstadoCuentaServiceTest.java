package com.autocentro.service;

import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.dto.response.EstadoCuentaResponse;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.Producto;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class EstadoCuentaServiceTest {

    @Autowired
    private EstadoCuentaService estadoCuentaService;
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

    // las respuestas (DTO) no cambian solas: para ver el estado real se relee la cuota
    private Cuota cuotaDe(VentaResponse venta, int numeroCuota) {
        for (CuotaResponse cuota : venta.getCuotas()) {
            if (cuota.getNumeroCuota() == numeroCuota) {
                return cuotaRepository.findById(cuota.getId()).orElseThrow();
            }
        }
        throw new IllegalStateException("No hay cuota " + numeroCuota);
    }

    @Test
    void despuesDeUnaVentaFinanciadaHayDoceCuotasPendientes() {
        ventaService.registrarVentaFinanciada(pedido(cliente.getId(), item(neumatico.getId(), 4)));

        assertEquals(12, estadoCuentaService.cuotasPendientes(cliente.getId()).size());
        assertEquals(0, estadoCuentaService.cuotasPagadas(cliente.getId()).size());
        assertMonto("480000.00", estadoCuentaService.saldoPendiente(cliente.getId()));
    }

    @Test
    void alPagarUnaCuotaPasaDePendienteAPagada() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));

        estadoCuentaService.pagarCuota(venta.getCuotas().get(0).getId());

        assertEquals(11, estadoCuentaService.cuotasPendientes(cliente.getId()).size());
        assertEquals(1, estadoCuentaService.cuotasPagadas(cliente.getId()).size());
        assertMonto("110000.00", estadoCuentaService.saldoPendiente(cliente.getId()));
    }

    @Test
    void detectaLasCuotasVencidas() {
        Venta venta = new Venta("VTA-TEST-1", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota1 = new Cuota(venta, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(10), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuota1);
        cuota1.setVenta(venta);

        Cuota cuota2 = new Cuota(venta, 2, new BigDecimal("100"),
                LocalDate.now().plusDays(20), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuota2);
        cuota2.setVenta(venta);
        ventaRepository.save(venta);

        assertEquals(2, estadoCuentaService.cuotasPendientes(cliente.getId()).size());
        List<CuotaResponse> vencidas = estadoCuentaService.cuotasVencidas(cliente.getId());
        assertEquals(1, vencidas.size());
        assertEquals(1, vencidas.get(0).getNumeroCuota());
    }

    @Test
    void unaCuotaPagadaNoCuentaComoVencida() {
        Venta venta = new Venta("VTA-TEST-2", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("100"), new BigDecimal("100"));
        Cuota vieja = new Cuota(venta, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(10), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(vieja);
        vieja.setVenta(venta);
        ventaRepository.save(venta);

        estadoCuentaService.pagarCuota(vieja.getId());

        assertEquals(0, estadoCuentaService.cuotasVencidas(cliente.getId()).size());
    }

    @Test
    void pagarUnaCuotaQueNoExisteTiraExcepcion() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> estadoCuentaService.pagarCuota(UUID.randomUUID()));
    }

    @Test
    void cobrarSiguientePagaSoloPrimeraEnOrdenCorrelativo() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));

        Cuota cuota1 = cuotaDe(venta, 1);
        Cuota cuota2 = cuotaDe(venta, 2);

        estadoCuentaService.cobrarSiguiente(venta.getId());

        assertEquals(EstadoCuota.PAGADA, cuota1.getEstado());
        assertEquals(EstadoCuota.ADEUDADA, cuota2.getEstado());
    }

    @Test
    void cobrarSiguienteLanzaExcepcionSinCuotasPendientes() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));

        List<UUID> cuotaIds = new ArrayList<>();
        for (CuotaResponse cuota : venta.getCuotas()) {
            cuotaIds.add(cuota.getId());
        }
        for (UUID cuotaId : cuotaIds) {
            estadoCuentaService.pagarCuota(cuotaId);
        }

        assertThrows(IllegalStateException.class, () -> estadoCuentaService.cobrarSiguiente(venta.getId()));
    }

    @Test
    void cobrarEnOrdenPagaTodasYCierraVenta() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));

        List<CuotaResponse> pagadas = estadoCuentaService.cobrarEnOrden(venta.getId());

        assertEquals(12, pagadas.size());
        Venta entidad = ventaRepository.findById(venta.getId()).orElseThrow();
        for (Cuota cuota : entidad.getCuotas()) {
            assertEquals(EstadoCuota.PAGADA, cuota.getEstado());
        }
        assertEquals(EstadoVenta.CERRADA, entidad.getEstadoVenta());
    }

    @Test
    void cobrarEnOrdenRespetaOrdenCorrelativo() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));

        List<CuotaResponse> pagadas = estadoCuentaService.cobrarEnOrden(venta.getId());

        assertEquals(1, pagadas.get(0).getNumeroCuota());
        assertEquals(2, pagadas.get(1).getNumeroCuota());
        assertEquals(12, pagadas.get(11).getNumeroCuota());
    }

    @Test
    void cobrarEnOrdenIgnoraAnuladasYCierraVenta() {
        Venta venta = new Venta("VTA-TEST-COB", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota1 = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().plusDays(30), EstadoCuota.ADEUDADA);
        Cuota cuota2 = new Cuota(venta, 2, new BigDecimal("100"), LocalDate.now().plusDays(60), EstadoCuota.ANULADA);
        venta.getCuotas().add(cuota1);
        venta.getCuotas().add(cuota2);
        cuota1.setVenta(venta);
        cuota2.setVenta(venta);
        ventaRepository.save(venta);

        List<CuotaResponse> pagadas = estadoCuentaService.cobrarEnOrden(venta.getId());

        assertEquals(1, pagadas.size());
        assertEquals(EstadoCuota.PAGADA, cuota1.getEstado());
        assertEquals(EstadoCuota.ANULADA, cuota2.getEstado());
        assertEquals(EstadoVenta.CERRADA, venta.getEstadoVenta());
    }

    @Test
    void cobrarSiguienteConCuotaVencida() {
        Venta venta = new Venta("VTA-TEST-VENC", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota1 = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().minusDays(5), EstadoCuota.VENCIDA);
        Cuota cuota2 = new Cuota(venta, 2, new BigDecimal("100"), LocalDate.now().plusDays(30), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuota1);
        venta.getCuotas().add(cuota2);
        cuota1.setVenta(venta);
        cuota2.setVenta(venta);
        ventaRepository.save(venta);

        CuotaResponse cobrada = estadoCuentaService.cobrarSiguiente(venta.getId());

        assertEquals(1, cobrada.getNumeroCuota());
        assertEquals(EstadoCuota.PAGADA, cuota1.getEstado());
        assertEquals(EstadoCuota.ADEUDADA, cuota2.getEstado());
    }

        @Test
    void estadoDeCuentaSinMovimientosEstaVacio() {
        EstadoCuentaResponse estado = estadoCuentaService.estadoDeCuenta(cliente.getId());

        assertEquals(cliente.getId(), estado.getClienteId());
        assertMonto("0.00", estado.getSaldoPendiente());
        assertEquals(0, estado.getVentas().size());
        assertEquals(0, estado.getCuotasPendientes().size());
        assertEquals(0, estado.getCuotasPagadas().size());
        assertEquals(0, estado.getCuotasVencidas().size());
    }

    @Test
    void estadoDeCuentaIncluyeVentasYSeparaPagadasDePendientes() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        estadoCuentaService.pagarCuota(venta.getCuotas().get(0).getId());

        EstadoCuentaResponse estado = estadoCuentaService.estadoDeCuenta(cliente.getId());

        assertEquals(1, estado.getVentas().size());
        assertEquals(11, estado.getCuotasPendientes().size());
        assertEquals(1, estado.getCuotasPagadas().size());
        assertMonto("110000.00", estado.getSaldoPendiente());
    }

    @Test
    void estadoDeCuentaSeparaLasCuotasVencidas() {
        Venta venta = new Venta("VTA-TEST-EC", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota1 = new Cuota(venta, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(10), EstadoCuota.ADEUDADA);
        Cuota cuota2 = new Cuota(venta, 2, new BigDecimal("100"),
                LocalDate.now().plusDays(20), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuota1);
        venta.getCuotas().add(cuota2);
        cuota1.setVenta(venta);
        cuota2.setVenta(venta);
        ventaRepository.save(venta);

        EstadoCuentaResponse estado = estadoCuentaService.estadoDeCuenta(cliente.getId());

        assertEquals(2, estado.getCuotasPendientes().size());
        assertEquals(1, estado.getCuotasVencidas().size());
        assertEquals(1, estado.getCuotasVencidas().get(0).getNumeroCuota());
        assertMonto("200.00", estado.getSaldoPendiente());
    }

    private static void assertMonto(String esperado, BigDecimal actual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(actual),
                "esperado " + esperado + " pero fue " + actual);
    }
}