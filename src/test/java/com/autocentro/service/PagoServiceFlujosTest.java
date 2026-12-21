package com.autocentro.service;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.PagoResponse;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.Producto;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Fase 6 con base real (H2): el cobro externo, la venta de contado y el cierre de la venta
@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class PagoServiceFlujosTest {

    private static final PagoTarjetaRequest TARJETA_OK =
            new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "123");
    private static final PagoTarjetaRequest TARJETA_RECHAZADA =
            new PagoTarjetaRequest("4111111111111110", "Ana Gomez", "12/30", "123");
    private static final PagoTarjetaRequest TARJETA_CVV_INVALIDO =
            new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "12");
    private static final PagoBilleteraRequest BILLETERA_OK = new PagoBilleteraRequest("TOKEN-ABC123");
    private static final PagoBilleteraRequest BILLETERA_RECHAZADA = new PagoBilleteraRequest("TOKEN-ABC120");

    @Autowired
    private PagoService pagoService;
    @Autowired
    private VentaService ventaService;
    @Autowired
    private EstadoCuentaService estadoCuentaService;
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
    void laVentaDeContadoSeCobraConTarjetaYSuCuotaUnicaQuedaSaldada() {
        VentaResponse venta = ventaContado();
        assertEquals(1, venta.getCuotas().size());
        UUID cuotaId = venta.getCuotas().get(0).getId();

        PagoResponse pago = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertEquals(cuotaId, pago.getCuotaId());
        assertEquals(1, pago.getNumeroCuota());
        assertEquals(0, venta.getCuotas().get(0).getImporte().compareTo(pago.getMonto()));
        assertEquals(EstadoCuota.PAGADA, estadoCuota(cuotaId));
        assertEquals(EstadoVenta.CERRADA, estadoVenta(venta.getId()));
    }

    @Test
    void laVentaDeContadoTambienSeCobraConBilletera() {
        VentaResponse venta = ventaContado();

        pagoService.cobrarConBilletera(venta.getId(), BILLETERA_OK);

        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(0).getId()));
        assertEquals(EstadoVenta.CERRADA, estadoVenta(venta.getId()));
    }

    @Test
    void siLaPasarelaRechazaLaVentaDeContadoSigueAbiertaYLaCuotaAdeudada() {
        VentaResponse venta = ventaContado();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_RECHAZADA));

        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(cuotaId));
        assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
    }

    @Test
    void unaVentaDeContadoYaSaldadaNoSePuedeCobrarDeNuevo() {
        VentaResponse venta = ventaContado();
        pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertThrows(IllegalStateException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK));
    }

   

    @Test
    void losCobrosSucesivosPaganLasCuotasEnOrdenYLaVentaSigueAbierta() {
        VentaResponse venta = ventaFinanciada();

        PagoResponse primero = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);
        PagoResponse segundo = pagoService.cobrarConBilletera(venta.getId(), BILLETERA_OK);
        PagoResponse tercero = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertEquals(1, primero.getNumeroCuota());
        assertEquals(2, segundo.getNumeroCuota());
        assertEquals(3, tercero.getNumeroCuota());
        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(0).getId()));
        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(1).getId()));
        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(2).getId()));
        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(venta.getCuotas().get(3).getId()));
        assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
    }

    @Test
    void unRechazoEnLaSegundaCuotaNoAlteraNiLaPagadaNiLaPendiente() {
        VentaResponse venta = ventaFinanciada();
        pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConBilletera(venta.getId(), BILLETERA_RECHAZADA));

        assertEquals(EstadoCuota.PAGADA, estadoCuota(venta.getCuotas().get(0).getId()));
        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(venta.getCuotas().get(1).getId()));
        assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
    }

    @Test
    void unCvvInvalidoRechazaElPagoYNoModificaLaCuota() {
        VentaResponse venta = ventaFinanciada();
        UUID cuotaId = venta.getCuotas().get(0).getId();

        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_CVV_INVALIDO));

        assertEquals(EstadoCuota.ADEUDADA, estadoCuota(cuotaId));
    }

    @Test
    void despuesDeUnRechazoElReintentoCobraLaMismaCuota() {
        VentaResponse venta = ventaFinanciada();
        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_RECHAZADA));

        PagoResponse reintento = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertEquals(1, reintento.getNumeroCuota());
        assertEquals(venta.getCuotas().get(0).getId(), reintento.getCuotaId());
        assertEquals(EstadoCuota.PAGADA, estadoCuota(reintento.getCuotaId()));
    }

    @Test
    void alCobrarLaUltimaCuotaLaVentaSeCierraYNoSeCobraMas() {
        VentaResponse venta = ventaFinanciada();
        assertEquals(12, venta.getCuotas().size());

        for (int i = 1; i <= 11; i++) {
            pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);
            assertEquals(EstadoVenta.ABIERTA, estadoVenta(venta.getId()));
        }
        PagoResponse ultima = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertEquals(12, ultima.getNumeroCuota());
        assertEquals(EstadoVenta.CERRADA, estadoVenta(venta.getId()));
        assertThrows(IllegalStateException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK));
    }

    @Test
    void lasCuotasAnuladasSeSaltanAlCobrar() {
        VentaResponse venta = ventaFinanciada();
        estadoCuentaService.anularCuota(venta.getCuotas().get(0).getId());

        PagoResponse pago = pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);

        assertEquals(2, pago.getNumeroCuota());
        assertEquals(EstadoCuota.ANULADA, estadoCuota(venta.getCuotas().get(0).getId()));
    }

   
    @Test
    void elSaldoDelClienteSoloBajaConUnCobroAprobado() {
        VentaResponse venta = ventaFinanciada();
        assertSaldo("120000.00");

        assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(venta.getId(), TARJETA_RECHAZADA));
        assertSaldo("120000.00");

        pagoService.cobrarConTarjeta(venta.getId(), TARJETA_OK);
        assertSaldo("110000.00");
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

    private void assertSaldo(String esperado) {
        BigDecimal saldo = estadoCuentaService.saldoPendiente(cliente.getId());
        assertEquals(0, new BigDecimal(esperado).compareTo(saldo),
                "esperado " + esperado + " pero fue " + saldo);
    }
}