package com.autocentro.service;

import com.autocentro.dto.request.VentaRequest;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.TipoVenta;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface VentaService {

    VentaResponse registrarVentaContado(VentaRequest request);

    VentaResponse registrarVentaFinanciada(VentaRequest request);

    List<VentaResponse> historialDeCliente(UUID clienteId);

    List<VentaResponse> ventasEntreFechas(LocalDate desde, LocalDate hasta);

    List<VentaResponse> ventasPorTipo(TipoVenta tipoVenta);

    // filtros opcionales y combinables
    List<VentaResponse> listar(LocalDate desde, LocalDate hasta, UUID clienteId, EstadoVenta estado);
}