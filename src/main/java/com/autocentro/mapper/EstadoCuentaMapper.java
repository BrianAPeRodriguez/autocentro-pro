package com.autocentro.mapper;

import com.autocentro.dto.response.EstadoCuentaResponse;
import com.autocentro.entity.Cuota;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class EstadoCuentaMapper {

    private EstadoCuentaMapper() {
    }

    public static EstadoCuentaResponse aResponse(UUID clienteId, BigDecimal saldoPendiente,
                                                 List<Cuota> pendientes, List<Cuota> pagadas,
                                                 List<Cuota> vencidas, BigDecimal tasaMoraDiaria) {
        EstadoCuentaResponse response = new EstadoCuentaResponse();
        response.setClienteId(clienteId);
        response.setSaldoPendiente(saldoPendiente);
        response.setCuotasPendientes(CuotaMapper.aResponse(pendientes, tasaMoraDiaria));
        response.setCuotasPagadas(CuotaMapper.aResponse(pagadas, tasaMoraDiaria));
        response.setCuotasVencidas(CuotaMapper.aResponse(vencidas, tasaMoraDiaria));
        return response;
    }
}