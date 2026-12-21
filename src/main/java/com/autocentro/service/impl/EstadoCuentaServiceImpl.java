package com.autocentro.service.impl;

import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.dto.response.EstadoCuentaResponse;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.Dinero;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.ZonaHoraria;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.mapper.CuotaMapper;
import com.autocentro.mapper.VentaMapper;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.EstadoCuentaService;
import com.autocentro.service.ParametroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EstadoCuentaServiceImpl implements EstadoCuentaService {

    private final CuotaRepository cuotaRepository;
    private final VentaRepository ventaRepository;
    private final ParametroService parametroService;

    public EstadoCuentaServiceImpl(CuotaRepository cuotaRepository, VentaRepository ventaRepository,
                                   ParametroService parametroService) {
        this.cuotaRepository = cuotaRepository;
        this.ventaRepository = ventaRepository;
        this.parametroService = parametroService;
    }

    @Override
    public List<CuotaResponse> cuotasPendientes(UUID clienteId) {
        return CuotaMapper.aResponse(pendientes(clienteId), tasaMoraDiaria());
    }

    @Override
    public List<CuotaResponse> cuotasPagadas(UUID clienteId) {
        return CuotaMapper.aResponse(cuotaRepository.findByVentaClienteIdAndEstadoOrderByFechaVencimientoAsc(
                clienteId, EstadoCuota.PAGADA), tasaMoraDiaria());
    }

    @Override
    public List<CuotaResponse> cuotasVencidas(UUID clienteId) {
        List<Cuota> cuotas = cuotaRepository.findByVentaClienteIdAndEstadoInAndFechaVencimientoBefore(
                clienteId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA), ZonaHoraria.hoy());
        for (Cuota cuota : cuotas) {
            cuota.actualizarEstadoPorVencimiento();
        }
        return CuotaMapper.aResponse(cuotas, tasaMoraDiaria());
    }

    @Override
    public BigDecimal saldoPendiente(UUID clienteId) {
        BigDecimal saldo = Dinero.cero();
        for (Cuota cuota : pendientes(clienteId)) {
            saldo = Dinero.sumar(saldo, cuota.getImporte());
        }
        return saldo;
    }

    @Override
    public CuotaResponse pagarCuota(UUID cuotaId) {
        return CuotaMapper.aResponse(pagar(cuotaId), tasaMoraDiaria());
    }

    @Override
    public CuotaResponse anularCuota(UUID cuotaId) {
        Cuota cuota = cuotaRepository.findById(cuotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuota", cuotaId));
        cuota.anular();
        if (cuota.getVenta() != null) {
            cuota.getVenta().verificarCierre();
            ventaRepository.save(cuota.getVenta());
        }
        return CuotaMapper.aResponse(cuotaRepository.save(cuota), tasaMoraDiaria());
    }

    @Override
    public CuotaResponse cobrarSiguiente(UUID ventaId) {
        List<Cuota> pendientes = cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(
                ventaId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA));
        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No hay cuotas pendientes para cobrar");
        }
        return CuotaMapper.aResponse(pagar(pendientes.get(0).getId()), tasaMoraDiaria());
    }

    @Override
    public List<CuotaResponse> cobrarEnOrden(UUID ventaId) {
        List<Cuota> pendientes = cuotaRepository.findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(
                ventaId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA));
        List<Cuota> pagadas = new ArrayList<>();
        for (Cuota cuota : pendientes) {
            pagadas.add(pagar(cuota.getId()));
        }
        return CuotaMapper.aResponse(pagadas, tasaMoraDiaria());
    }

    @Override
    public EstadoCuentaResponse estadoDeCuenta(UUID clienteId) {
        BigDecimal tasa = tasaMoraDiaria();
        // se buscan las cuotas pendientes una sola vez
        List<Cuota> pendientes = pendientes(clienteId);

        BigDecimal saldo = Dinero.cero();
        List<Cuota> vencidas = new ArrayList<>();
        for (Cuota cuota : pendientes) {
            saldo = Dinero.sumar(saldo, cuota.getImporte());
            if (cuota.getEstado() == EstadoCuota.VENCIDA) {
                vencidas.add(cuota);
            }
        }

        EstadoCuentaResponse response = new EstadoCuentaResponse();
        response.setClienteId(clienteId);
        response.setSaldoPendiente(saldo);
        response.setCuotasPendientes(CuotaMapper.aResponse(pendientes, tasa));
        response.setCuotasPagadas(CuotaMapper.aResponse(
                cuotaRepository.findByVentaClienteIdAndEstadoOrderByFechaVencimientoAsc(
                        clienteId, EstadoCuota.PAGADA), tasa));
        response.setCuotasVencidas(CuotaMapper.aResponse(vencidas, tasa));
        response.setVentas(VentaMapper.aResponse(
                ventaRepository.findByClienteIdOrderByFechaRegistroDesc(clienteId), tasa));
        return response;
    }

    private BigDecimal tasaMoraDiaria() {
        return parametroService.getDecimal(ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));
    }

    private List<Cuota> pendientes(UUID clienteId) {
        List<Cuota> cuotas = cuotaRepository.findByVentaClienteIdAndEstadoInOrderByFechaVencimientoAsc(
                clienteId, List.of(EstadoCuota.ADEUDADA, EstadoCuota.VENCIDA));
        for (Cuota cuota : cuotas) {
            cuota.actualizarEstadoPorVencimiento();
        }
        return cuotas;
    }

    private Cuota pagar(UUID cuotaId) {
        Cuota cuota = cuotaRepository.findById(cuotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuota", cuotaId));
        cuota.pagar();
        if (cuota.getVenta() != null) {
            cuota.getVenta().verificarCierre();
            ventaRepository.save(cuota.getVenta());
        }
        return cuotaRepository.save(cuota);
    }
}