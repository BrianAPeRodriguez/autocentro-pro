package com.autocentro.service;

import com.autocentro.dto.response.CuotaResponse;

import java.util.List;

public interface CobranzaService {

    int marcarCuotasVencidas();

    List<CuotaResponse> cuotasProximasAVencer();

    List<CuotaResponse> cuotasProximasAVencer(int diasAnticipacion);
}
