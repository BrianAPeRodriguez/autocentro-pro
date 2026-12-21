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
import com.autocentro.service.PagoService;
import com.autocentro.service.ParametroService;
import com.autocentro.service.pasarela.PasarelaPago;
import com.autocentro.service.pasarela.ResultadoPasarela;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class PagoServiceImpl implements PagoService {

    private final VentaRepository ventaRepository;
    private final CuotaRepository cuotaRepository;
    private final EstadoCuentaService estadoCuentaService;
    private final ParametroService parametroService;
    private final Map<MedioPago, PasarelaPago> pasarelas;

    public PagoServiceImpl(VentaRepository ventaRepository, CuotaRepository cuotaRepository,
                           EstadoCuentaService estadoCuentaService, ParametroService parametroService,
                           List<PasarelaPago> pasarelas) {
        this.ventaRepository = ventaRepository;
        this.cuotaRepository = cuotaRepository;
        this.estadoCuentaService = estadoCuentaService;
        this.parametroService = parametroService;
        this.pasarelas = new EnumMap<>(MedioPago.class);
        for (PasarelaPago pasarela : pasarelas) {
            this.pasarelas.put(pasarela.getMedioPago(), pasarela);
        }
    }

    @Override
    public PagoResponse cobrarConTarjeta(UUID ventaId, PagoTarjetaRequest request) {
        return cobrar(ventaId, request);
    }

    @Override
    public PagoResponse cobrarConBilletera(UUID ventaId, PagoBilleteraRequest request) {
        return cobrar(ventaId, request);
    }

    private PagoResponse cobrar(UUID ventaId, PagoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("El pago no puede ser nulo");
        }
        if (!ventaRepository.existsById(ventaId)) {
            throw new RecursoNoEncontradoException("Venta", ventaId);
        }

        List<Cuota> pendientes = cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(
                ventaId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA));
        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No hay cuotas pendientes para cobrar");
        }

        Cuota cuota = pendientes.get(0);
        cuota.actualizarEstadoPorVencimiento();
        BigDecimal monto = cuota.importeConMora(tasaMoraDiaria());

        PasarelaPago pasarela = pasarelas.get(request.getMedioPago());
        if (pasarela == null) {
            throw new IllegalArgumentException("El medio de pago no esta soportado");
        }

        ResultadoPasarela resultado = pasarela.procesar(request, monto);
        if (!resultado.isAprobado()) {
            throw new PagoRechazadoException(resultado.getMensaje());
        }

        CuotaResponse cuotaPagada = estadoCuentaService.pagarCuota(cuota.getId());

        PagoResponse response = new PagoResponse();
        response.setVentaId(ventaId);
        response.setCuotaId(cuotaPagada.getId());
        response.setNumeroCuota(cuotaPagada.getNumeroCuota());
        response.setMedioPago(request.getMedioPago());
        response.setMonto(monto);
        response.setCodigoAutorizacion(resultado.getCodigoAutorizacion());
        response.setMensaje(resultado.getMensaje());
        response.setAprobado(true);
        return response;
    }

    private BigDecimal tasaMoraDiaria() {
        return parametroService.getDecimal(ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));
    }
}
