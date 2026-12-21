package com.autocentro.service.impl;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.dto.response.PagoResponse;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.PagoRechazadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.EstadoCuentaService;
import com.autocentro.service.ParametroService;
import com.autocentro.service.pasarela.PasarelaPago;
import com.autocentro.service.pasarela.ResultadoPasarela;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class PagoServiceImplTest {

    private VentaRepository ventaRepository;
    private CuotaRepository cuotaRepository;
    private EstadoCuentaService estadoCuentaService;
    private ParametroService parametroService;
    private PasarelaPago pasarelaTarjeta;
    private PasarelaPago pasarelaBilletera;
    private PagoServiceImpl pagoService;

    private UUID ventaId;
    private Cuota cuota1;
    private Cuota cuota2;

    private final PagoTarjetaRequest tarjeta =
            new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "123");
    private final PagoBilleteraRequest billetera = new PagoBilleteraRequest("TOKEN-ABC123");

    @BeforeEach
    void setUp() {
        ventaRepository = mock(VentaRepository.class);
        cuotaRepository = mock(CuotaRepository.class);
        estadoCuentaService = mock(EstadoCuentaService.class);
        parametroService = mock(ParametroService.class);
        pasarelaTarjeta = mock(PasarelaPago.class);
        pasarelaBilletera = mock(PasarelaPago.class);

        when(pasarelaTarjeta.getMedioPago()).thenReturn(MedioPago.TARJETA);
        when(pasarelaBilletera.getMedioPago()).thenReturn(MedioPago.BILLETERA);
        when(parametroService.getDecimal(eq(ParametroService.TASA_MORA_DIARIA), any(BigDecimal.class)))
                .thenReturn(new BigDecimal("0.15"));

        pagoService = new PagoServiceImpl(ventaRepository, cuotaRepository, estadoCuentaService,
                parametroService, List.of(pasarelaTarjeta, pasarelaBilletera));

        ventaId = UUID.randomUUID();
        when(ventaRepository.existsById(ventaId)).thenReturn(true);

        cuota1 = cuota(1, "100.00", LocalDate.now().plusDays(30));
        cuota2 = cuota(2, "100.00", LocalDate.now().plusDays(60));
        cuotasPendientes(cuota1, cuota2);
        when(estadoCuentaService.pagarCuota(cuota1.getId())).thenReturn(respuestaCuota(cuota1));
        when(estadoCuentaService.pagarCuota(cuota2.getId())).thenReturn(respuestaCuota(cuota2));
    }



    @Test
    void siLaPasarelaApruebaMarcaLaCuotaPagadaYDevuelveElPago() {
        apruebaTarjeta("AUT-AAAA1111");

        PagoResponse respuesta = pagoService.cobrarConTarjeta(ventaId, tarjeta);

        verify(estadoCuentaService).pagarCuota(cuota1.getId());
        assertTrue(respuesta.isAprobado());
        assertEquals(ventaId, respuesta.getVentaId());
        assertEquals(cuota1.getId(), respuesta.getCuotaId());
        assertEquals(1, respuesta.getNumeroCuota());
        assertEquals(MedioPago.TARJETA, respuesta.getMedioPago());
        assertEquals("AUT-AAAA1111", respuesta.getCodigoAutorizacion());
        assertEquals(0, new BigDecimal("100.00").compareTo(respuesta.getMonto()));
    }

    @Test
    void cobraSiempreLaPrimeraCuotaPendienteEnOrden() {
        apruebaTarjeta("AUT-AAAA1111");

        pagoService.cobrarConTarjeta(ventaId, tarjeta);

        verify(estadoCuentaService).pagarCuota(cuota1.getId());
        verify(estadoCuentaService, never()).pagarCuota(cuota2.getId());
    }

    @Test
    void primeroConsultaALaPasarelaYDespuesMarcaLaCuota() {
        apruebaTarjeta("AUT-AAAA1111");

        pagoService.cobrarConTarjeta(ventaId, tarjeta);

        InOrder orden = inOrder(pasarelaTarjeta, estadoCuentaService);
        orden.verify(pasarelaTarjeta).procesar(any(PagoRequest.class), any(BigDecimal.class));
        orden.verify(estadoCuentaService).pagarCuota(cuota1.getId());
    }

    @Test
    void elCobroConBilleteraUsaLaPasarelaDeBilleteraYNoLaDeTarjeta() {
        when(pasarelaBilletera.procesar(any(PagoRequest.class), any(BigDecimal.class)))
                .thenReturn(ResultadoPasarela.aprobado("AUT-BBBB2222"));

        PagoResponse respuesta = pagoService.cobrarConBilletera(ventaId, billetera);

        assertEquals(MedioPago.BILLETERA, respuesta.getMedioPago());
        assertEquals("AUT-BBBB2222", respuesta.getCodigoAutorizacion());
        verify(pasarelaBilletera).procesar(eq(billetera),
                argThat(monto -> monto.compareTo(new BigDecimal("100.00")) == 0));
        verify(pasarelaTarjeta, never()).procesar(any(PagoRequest.class), any(BigDecimal.class));
        verify(estadoCuentaService).pagarCuota(cuota1.getId());
    }

    @Test
    void laPasarelaRecibeElImporteConMoraSiLaCuotaEstaVencida() {
        Cuota vencida = cuota(1, "100.00", LocalDate.now().minusDays(10));
        cuotasPendientes(vencida);
        when(estadoCuentaService.pagarCuota(vencida.getId())).thenReturn(respuestaCuota(vencida));
        apruebaTarjeta("AUT-AAAA1111");

        PagoResponse respuesta = pagoService.cobrarConTarjeta(ventaId, tarjeta);

        ArgumentCaptor<BigDecimal> monto = ArgumentCaptor.forClass(BigDecimal.class);
        verify(pasarelaTarjeta).procesar(eq(tarjeta), monto.capture());
        // 100 + 10 dias * 0,15% = 101,50
        assertEquals(0, new BigDecimal("101.50").compareTo(monto.getValue()));
        assertEquals(0, new BigDecimal("101.50").compareTo(respuesta.getMonto()));
    }

    

    @Test
    void siLaPasarelaLanzaRechazoNoSeMarcaNingunaCuota() {
        when(pasarelaTarjeta.procesar(any(PagoRequest.class), any(BigDecimal.class)))
                .thenThrow(new PagoRechazadoException("La tarjeta fue rechazada"));

        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConTarjeta(ventaId, tarjeta));

        assertEquals("La tarjeta fue rechazada", error.getMessage());
        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
        assertEquals(EstadoCuota.ADEUDADA, cuota1.getEstado());
        assertEquals(EstadoCuota.ADEUDADA, cuota2.getEstado());
    }

    @Test
    void siLaPasarelaDevuelveUnResultadoNoAprobadoTambienSeRechaza() {
        when(pasarelaBilletera.procesar(any(PagoRequest.class), any(BigDecimal.class)))
                .thenReturn(ResultadoPasarela.rechazado("Fondos insuficientes"));

        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pagoService.cobrarConBilletera(ventaId, billetera));

        assertEquals("Fondos insuficientes", error.getMessage());
        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
        assertEquals(EstadoCuota.ADEUDADA, cuota1.getEstado());
    }

    @Test
    void despuesDeUnRechazoSePuedeReintentarYSeCobraLaMismaCuota() {
        when(pasarelaTarjeta.procesar(any(PagoRequest.class), any(BigDecimal.class)))
                .thenThrow(new PagoRechazadoException("La tarjeta fue rechazada"))
                .thenReturn(ResultadoPasarela.aprobado("AUT-CCCC3333"));

        assertThrows(PagoRechazadoException.class, () -> pagoService.cobrarConTarjeta(ventaId, tarjeta));
        PagoResponse reintento = pagoService.cobrarConTarjeta(ventaId, tarjeta);

        assertEquals(1, reintento.getNumeroCuota());
        verify(estadoCuentaService, times(1)).pagarCuota(cuota1.getId());
    }

    

    @Test
    void unaVentaInexistenteLanzaRecursoNoEncontradoYNoLlamaALaPasarela() {
        UUID otraVenta = UUID.randomUUID();
        when(ventaRepository.existsById(otraVenta)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class,
                () -> pagoService.cobrarConTarjeta(otraVenta, tarjeta));

        verify(pasarelaTarjeta, never()).procesar(any(PagoRequest.class), any(BigDecimal.class));
        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
    }

    @Test
    void sinCuotasPendientesLanzaIllegalStateYNoLlamaALaPasarela() {
        when(cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(eq(ventaId), anyList()))
                .thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> pagoService.cobrarConTarjeta(ventaId, tarjeta));

        verify(pasarelaTarjeta, never()).procesar(any(PagoRequest.class), any(BigDecimal.class));
        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
    }

    @Test
    void unPagoNuloEsUnArgumentoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> pagoService.cobrarConTarjeta(ventaId, null));
        assertThrows(IllegalArgumentException.class, () -> pagoService.cobrarConBilletera(ventaId, null));

        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
    }

    @Test
    void siNoHayPasarelaParaElMedioLanzaArgumentoInvalido() {
        PagoServiceImpl soloTarjeta = new PagoServiceImpl(ventaRepository, cuotaRepository,
                estadoCuentaService, parametroService, List.of(pasarelaTarjeta));

        assertThrows(IllegalArgumentException.class, () -> soloTarjeta.cobrarConBilletera(ventaId, billetera));

        verify(pasarelaTarjeta, never()).procesar(any(PagoRequest.class), any(BigDecimal.class));
        verify(estadoCuentaService, never()).pagarCuota(any(UUID.class));
    }



    private void apruebaTarjeta(String codigo) {
        when(pasarelaTarjeta.procesar(any(PagoRequest.class), any(BigDecimal.class)))
                .thenReturn(ResultadoPasarela.aprobado(codigo));
    }

    private void cuotasPendientes(Cuota... cuotas) {
        when(cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(eq(ventaId), anyList()))
                .thenReturn(List.of(cuotas));
    }

    private Cuota cuota(int numero, String importe, LocalDate vencimiento) {
        Cuota cuota = new Cuota(null, numero, new BigDecimal(importe), vencimiento, EstadoCuota.ADEUDADA);
        cuota.setId(UUID.randomUUID());
        return cuota;
    }

    private CuotaResponse respuestaCuota(Cuota cuota) {
        CuotaResponse response = new CuotaResponse();
        response.setId(cuota.getId());
        response.setNumeroCuota(cuota.getNumeroCuota());
        response.setImporte(cuota.getImporte());
        response.setEstado(EstadoCuota.PAGADA);
        return response;
    }
}