package com.autocentro.service;

import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.dto.response.EstadoCuentaResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface EstadoCuentaService {

    List<CuotaResponse> cuotasPendientes(UUID clienteId);

    List<CuotaResponse> cuotasPagadas(UUID clienteId);

    List<CuotaResponse> cuotasVencidas(UUID clienteId);

    BigDecimal saldoPendiente(UUID clienteId);

    CuotaResponse pagarCuota(UUID cuotaId);

    CuotaResponse anularCuota(UUID cuotaId);

    CuotaResponse cobrarSiguiente(UUID ventaId);

    List<CuotaResponse> cobrarEnOrden(UUID ventaId);

    // saldo, cuotas pendientes / pagadas / vencidas e historial de ventas
    EstadoCuentaResponse estadoDeCuenta(UUID clienteId);
}