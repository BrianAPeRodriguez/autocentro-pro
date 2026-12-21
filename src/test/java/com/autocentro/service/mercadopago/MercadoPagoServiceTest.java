package com.autocentro.service.mercadopago;

import com.autocentro.dto.request.MercadoPagoPreferenciaRequest;
import com.autocentro.dto.request.MercadoPagoWebhookRequest;
import com.autocentro.dto.response.MercadoPagoPagoResponse;
import com.autocentro.dto.response.MercadoPagoPreferenciaResponse;
import com.autocentro.dto.response.PagoMercadoPagoResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.MedioPago;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.DatosDePrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class MercadoPagoServiceTest {

    @MockitoBean
    private MercadoPagoClient mercadoPagoClient;

    @Autowired
    private MercadoPagoService mercadoPagoService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private CuotaRepository cuotaRepository;

    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30999888", "Ana", "Gomez", null, null, null);
        when(mercadoPagoClient.getNotificationUrl()).thenReturn(Optional.empty());
    }

    @Test
    void crearCheckoutDevuelveElLinkDePagoYNoPagaLaCuota() {
        Venta venta = ventaConCuota("VTA-MP-1", new BigDecimal("100"), LocalDate.now(), EstadoCuota.ADEUDADA);
        stubPreferencia();

        PagoMercadoPagoResponse respuesta = mercadoPagoService.crearCheckout(venta.getId());

        assertEquals(venta.getId(), respuesta.getVentaId());
        assertEquals(venta.getCuotas().get(0).getId(), respuesta.getCuotaId());
        assertEquals(1, respuesta.getNumeroCuota());
        assertEquals(MedioPago.MERCADO_PAGO, respuesta.getMedioPago());
        assertMonto("100.00", respuesta.getMonto());
        assertEquals("PREF-123", respuesta.getPreferenceId());
        assertEquals("https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123", respuesta.getInitPoint());
        assertEquals("https://sandbox.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123", respuesta.getSandboxInitPoint());
        assertEquals(EstadoCuota.ADEUDADA, cuotaDe(respuesta.getCuotaId()).getEstado());
    }

    @Test
    void crearCheckoutEnviaLaReferenciaDeLaCuotaEnLaPreferencia() {
        Venta venta = ventaConCuota("VTA-MP-2", new BigDecimal("100"), LocalDate.now(), EstadoCuota.ADEUDADA);
        stubPreferencia();

        mercadoPagoService.crearCheckout(venta.getId());

        ArgumentCaptor<MercadoPagoPreferenciaRequest> captor =
                ArgumentCaptor.forClass(MercadoPagoPreferenciaRequest.class);
        verify(mercadoPagoClient).crearPreferencia(captor.capture());
        assertEquals(venta.getCuotas().get(0).getId().toString(), captor.getValue().getExternal_reference());
        assertEquals("ARS", captor.getValue().getItems().get(0).getCurrency_id());
        assertMonto("100.00", captor.getValue().getItems().get(0).getUnit_price());
    }

    @Test
    void crearCheckoutConVentaInexistenteLanzaRecursoNoEncontrado() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> mercadoPagoService.crearCheckout(UUID.randomUUID()));
        verify(mercadoPagoClient, never()).crearPreferencia(any());
    }

    @Test
    void crearCheckoutSinCuotasPendientesLanzaIllegalStateException() {
        Venta venta = ventaConCuota("VTA-MP-3", new BigDecimal("100"), LocalDate.now(), EstadoCuota.PAGADA);

        assertThrows(IllegalStateException.class,
                () -> mercadoPagoService.crearCheckout(venta.getId()));
        verify(mercadoPagoClient, never()).crearPreferencia(any());
    }

    @Test
    void webhookConPagoAprobadoMarcaLaCuotaPagada() {
        Venta venta = ventaConCuota("VTA-MP-4", new BigDecimal("100"), LocalDate.now(), EstadoCuota.ADEUDADA);
        UUID cuotaId = venta.getCuotas().get(0).getId();
        stubPago("123456", "approved", cuotaId.toString());

        mercadoPagoService.procesarNotificacion(webhook("payment", "123456"));

        assertEquals(EstadoCuota.PAGADA, cuotaDe(cuotaId).getEstado());
    }

    @Test
    void webhookConPagoNoAprobadoNoTocaLaCuota() {
        Venta venta = ventaConCuota("VTA-MP-5", new BigDecimal("100"), LocalDate.now(), EstadoCuota.ADEUDADA);
        UUID cuotaId = venta.getCuotas().get(0).getId();
        stubPago("123457", "pending", cuotaId.toString());

        mercadoPagoService.procesarNotificacion(webhook("payment", "123457"));

        assertEquals(EstadoCuota.ADEUDADA, cuotaDe(cuotaId).getEstado());
    }

    @Test
    void webhookConTipoDistintoAPaymentSeIgnora() {
        mercadoPagoService.procesarNotificacion(webhook("merchant_order", "123458"));

        verify(mercadoPagoClient, never()).obtenerPago(any());
    }

    @Test
    void webhookConPagoYaAcreditadoSeIgnoraSinError() {
        Venta venta = ventaConCuota("VTA-MP-6", new BigDecimal("100"), LocalDate.now(), EstadoCuota.PAGADA);
        UUID cuotaId = venta.getCuotas().get(0).getId();
        stubPago("123459", "approved", cuotaId.toString());

        mercadoPagoService.procesarNotificacion(webhook("payment", "123459"));

        assertEquals(EstadoCuota.PAGADA, cuotaDe(cuotaId).getEstado());
    }

    @Test
    void webhookConReferenciaInvalidaSeIgnoraSinError() {
        stubPago("123460", "approved", "no-es-un-uuid");

        mercadoPagoService.procesarNotificacion(webhook("payment", "123460"));

        verify(mercadoPagoClient).obtenerPago("123460");
    }

    @Test
    void webhookConCuotaInexistenteSeIgnoraSinError() {
        stubPago("123461", "approved", UUID.randomUUID().toString());

        mercadoPagoService.procesarNotificacion(webhook("payment", "123461"));

        verify(mercadoPagoClient).obtenerPago("123461");
    }

    private void stubPreferencia() {
        MercadoPagoPreferenciaResponse preferencia = new MercadoPagoPreferenciaResponse();
        preferencia.setId("PREF-123");
        preferencia.setInit_point("https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123");
        preferencia.setSandbox_init_point("https://sandbox.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123");
        when(mercadoPagoClient.crearPreferencia(any(MercadoPagoPreferenciaRequest.class)))
                .thenReturn(preferencia);
    }

    private void stubPago(String pagoId, String status, String externalReference) {
        MercadoPagoPagoResponse pago = new MercadoPagoPagoResponse();
        pago.setId(pagoId);
        pago.setStatus(status);
        pago.setExternal_reference(externalReference);
        pago.setTransaction_amount(new BigDecimal("100.00"));
        when(mercadoPagoClient.obtenerPago(pagoId)).thenReturn(pago);
    }

    private MercadoPagoWebhookRequest webhook(String tipo, String pagoId) {
        MercadoPagoWebhookRequest request = new MercadoPagoWebhookRequest();
        request.setType(tipo);
        MercadoPagoWebhookRequest.WebhookData data = new MercadoPagoWebhookRequest.WebhookData();
        data.setId(pagoId);
        request.setData(data);
        return request;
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
