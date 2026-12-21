package com.autocentro.service.mercadopago;

import com.autocentro.dto.request.MercadoPagoItemRequest;
import com.autocentro.dto.request.MercadoPagoPreferenciaRequest;
import com.autocentro.dto.request.MercadoPagoWebhookRequest;
import com.autocentro.dto.response.MercadoPagoPagoResponse;
import com.autocentro.dto.response.MercadoPagoPreferenciaResponse;
import com.autocentro.dto.response.PagoMercadoPagoResponse;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.MedioPago;
import com.autocentro.entity.Venta;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.EstadoCuentaService;
import com.autocentro.service.ParametroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MercadoPagoServiceImpl implements MercadoPagoService {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoServiceImpl.class);
    private static final String TIPO_PAGO = "payment";
    private static final String ESTADO_APROBADO = "approved";
    private static final String MONEDA = "ARS";

    private final VentaRepository ventaRepository;
    private final CuotaRepository cuotaRepository;
    private final EstadoCuentaService estadoCuentaService;
    private final ParametroService parametroService;
    private final MercadoPagoClient mercadoPagoClient;

    public MercadoPagoServiceImpl(VentaRepository ventaRepository, CuotaRepository cuotaRepository,
                                  EstadoCuentaService estadoCuentaService, ParametroService parametroService,
                                  MercadoPagoClient mercadoPagoClient) {
        this.ventaRepository = ventaRepository;
        this.cuotaRepository = cuotaRepository;
        this.estadoCuentaService = estadoCuentaService;
        this.parametroService = parametroService;
        this.mercadoPagoClient = mercadoPagoClient;
    }

    @Override
    public PagoMercadoPagoResponse crearCheckout(UUID ventaId) {
        Venta venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta", ventaId));

        List<Cuota> pendientes = cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(
                ventaId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA));
        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No hay cuotas pendientes para cobrar");
        }

        Cuota cuota = pendientes.get(0);
        cuota.actualizarEstadoPorVencimiento();
        BigDecimal monto = cuota.importeConMora(tasaMoraDiaria());

        MercadoPagoPreferenciaRequest preferencia = new MercadoPagoPreferenciaRequest();
        MercadoPagoItemRequest item = new MercadoPagoItemRequest(
                "Cuota " + cuota.getNumeroCuota() + " - Venta " + venta.getCodigoComprobante(),
                1, monto, MONEDA);
        preferencia.setItems(List.of(item));
        preferencia.setExternal_reference(cuota.getId().toString());
        mercadoPagoClient.getNotificationUrl().ifPresent(preferencia::setNotification_url);

        MercadoPagoPreferenciaResponse mp = mercadoPagoClient.crearPreferencia(preferencia);

        PagoMercadoPagoResponse response = new PagoMercadoPagoResponse();
        response.setVentaId(ventaId);
        response.setCuotaId(cuota.getId());
        response.setNumeroCuota(cuota.getNumeroCuota());
        response.setMedioPago(MedioPago.MERCADO_PAGO);
        response.setMonto(monto);
        response.setPreferenceId(mp.getId());
        response.setInitPoint(mp.getInit_point());
        response.setSandboxInitPoint(mp.getSandbox_init_point());
        return response;
    }

    @Override
    public void procesarNotificacion(MercadoPagoWebhookRequest request) {
        if (request == null || !TIPO_PAGO.equalsIgnoreCase(request.eventoTipo())) {
            log.info("Notificacion de Mercado Pago ignorada: tipo {}", request == null ? null : request.eventoTipo());
            return;
        }
        String pagoId = request.pagoId();
        if (pagoId == null || pagoId.isBlank()) {
            log.info("Notificacion de Mercado Pago sin identificador de pago, se ignora");
            return;
        }

        MercadoPagoPagoResponse pago = mercadoPagoClient.obtenerPago(pagoId);
        if (!ESTADO_APROBADO.equalsIgnoreCase(pago.getStatus())) {
            log.info("Pago {} con estado {} en Mercado Pago, no se marca la cuota", pagoId, pago.getStatus());
            return;
        }

        UUID cuotaId = parsearReferencia(pago.getExternal_reference());
        if (cuotaId == null) {
            log.warn("Pago {} aprobado sin external_reference valido, se ignora", pagoId);
            return;
        }
        try {
            estadoCuentaService.pagarCuota(cuotaId);
            log.info("Cuota {} marcada como pagada por Mercado Pago (pago {})", cuotaId, pagoId);
        } catch (RecursoNoEncontradoException cuotaInexistente) {
            log.warn("Pago {} aprobado para una cuota inexistente ({}), se ignora: {}",
                    pagoId, cuotaId, cuotaInexistente.getMessage());
        } catch (IllegalStateException cuotaYaPagada) {
            log.info("Pago {} aprobado para una cuota ya pagada ({}), se ignora: {}",
                    pagoId, cuotaId, cuotaYaPagada.getMessage());
        }
    }

    private UUID parsearReferencia(String referencia) {
        if (referencia == null || referencia.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(referencia.trim());
        } catch (IllegalArgumentException referenciaInvalida) {
            log.debug("external_reference con formato invalido: {}", referenciaInvalida.getMessage());
            return null;
        }
    }

    private BigDecimal tasaMoraDiaria() {
        return parametroService.getDecimal(ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));
    }
}
