package com.autocentro.service;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.PagoResponse;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.MedioPago;
import com.autocentro.entity.Producto;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.exception.PagoRechazadoException;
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
import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class PagoServiceTest {

    @Autowired
    private PagoService pagoService;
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
    void cobraLaPrimeraCuotaConTarjetaYLaMarcaPagada() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        PagoTarjetaRequest request = new PagoTarjetaRequest(
                "4111111111111111", "Ana Gomez", "12/30", "123");

        PagoResponse respuesta = pagoService.cobrarConTarjeta(venta.getId(), request);

        assertTrue(respuesta.isAprobado());
        assertEquals(MedioPago.TARJETA, respuesta.getMedioPago());
        assertNotNull(respuesta.getCodigoAutorizacion());
        assertTrue(respuesta.getCodigoAutorizacion().startsWith("AUT-"));
        assertEquals(1, respuesta.getNumeroCuota());
        assertMonto("10000.00", respuesta.getMonto());
        assertEquals(venta.getCuotas().get(0).getId(), respuesta.getCuotaId());
        assertEquals(EstadoCuota.PAGADA, cuotaDe(respuesta.getCuotaId()).getEstado());
    }

    @Test
    void cobraLaPrimeraCuotaConBilleteraYLaMarcaPagada() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        PagoBilleteraRequest request = new PagoBilleteraRequest("TOKEN-ABC123");

        PagoResponse respuesta = pagoService.cobrarConBilletera(venta.getId(), request);

        assertTrue(respuesta.isAprobado());
        assertEquals(MedioPago.BILLETERA, respuesta.getMedioPago());
        assertTrue(respuesta.getCodigoAutorizacion().startsWith("AUT-"));
        assertEquals(1, respuesta.getNumeroCuota());
        assertEquals(EstadoCuota.PAGADA, cuotaDe(respuesta.getCuotaId()).getEstado());
    }

    @Test
    void noMarcaLaCuotaPagadaSiLaPasarelaRechaza() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(neumatico.getId(), 1)));
        PagoTarjetaRequest request = new PagoTarjetaRequest(
                "4111111111111110", "Ana Gomez", "12/30", "123");
        UUID cuotaId = venta.getCuotas().get(0).getId();

        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), request));

        assertEquals(EstadoCuota.ADEUDADA, cuotaDe(cuotaId).getEstado());
    }

    @Test
    void cobraElImporteConMoraSiLaCuotaEstaVencida() {
        Venta venta = ventaConCuota("VTA-MORA-1", new BigDecimal("100"),
                LocalDate.now().minusDays(10), EstadoCuota.ADEUDADA);
        PagoTarjetaRequest request = new PagoTarjetaRequest(
                "4111111111111111", "Ana Gomez", "12/30", "123");

        PagoResponse respuesta = pagoService.cobrarConTarjeta(venta.getId(), request);

        assertMonto("101.50", respuesta.getMonto());
        assertEquals(EstadoCuota.PAGADA, cuotaDe(respuesta.getCuotaId()).getEstado());
    }

    @Test
    void sinCuotasPendientesLanzaIllegalStateException() {
        Venta venta = ventaConCuota("VTA-PAGADA-1", new BigDecimal("100"),
                LocalDate.now(), EstadoCuota.PAGADA);
        PagoTarjetaRequest request = new PagoTarjetaRequest(
                "4111111111111111", "Ana Gomez", "12/30", "123");

        assertThrows(IllegalStateException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), request));
    }

    @Test
    void unaVentaInexistenteLanzaRecursoNoEncontrado() {
        PagoTarjetaRequest request = new PagoTarjetaRequest(
                "4111111111111111", "Ana Gomez", "12/30", "123");

        assertThrows(RecursoNoEncontradoException.class,
                () -> pagoService.cobrarConTarjeta(UUID.randomUUID(), request));
    }

    private Venta ventaConCuota(String codigo, BigDecimal importe, LocalDate vencimiento,
                                EstadoCuota estado) {
        Venta venta = new Venta(codigo, LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                importe, importe);
        Cuota cuota = new Cuota(venta, 1, importe, vencimiento, estado);
        venta.getCuotas().add(cuota);
        cuota.setVenta(venta);
        return ventaRepository.save(venta);
    }

    private Cuota cuotaDe(UUID cuotaId) {
        return cuotaRepository.findById(cuotaId).orElseThrow();
    }

    private static void assertMonto(String esperado, BigDecimal actual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(actual),
                "esperado " + esperado + " pero fue " + actual);
    }
}
