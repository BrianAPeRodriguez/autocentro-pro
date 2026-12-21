package com.autocentro.mapper;

import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.entity.Cuota;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CuotaMapper {

    private CuotaMapper() {
    }

    // la tasa de mora diaria (en porcentaje, ej: 0.15) la lee el servicio de ParametroService
    public static CuotaResponse aResponse(Cuota cuota, BigDecimal tasaMoraDiaria) {
        CuotaResponse response = new CuotaResponse();
        response.setId(cuota.getId());
        response.setNumeroCuota(cuota.getNumeroCuota());
        response.setImporte(cuota.getImporte());
        response.setFechaVencimiento(cuota.getFechaVencimiento());
        response.setEstado(cuota.getEstado());
        response.setDiasMora(cuota.diasMora());
        response.setMora(cuota.calcularMora(tasaMoraDiaria));
        response.setImporteConMora(cuota.importeConMora(tasaMoraDiaria));
        return response;
    }

    public static List<CuotaResponse> aResponse(List<Cuota> cuotas, BigDecimal tasaMoraDiaria) {
        List<CuotaResponse> lista = new ArrayList<>();
        for (Cuota cuota : cuotas) {
            lista.add(aResponse(cuota, tasaMoraDiaria));
        }
        return lista;
    }
}