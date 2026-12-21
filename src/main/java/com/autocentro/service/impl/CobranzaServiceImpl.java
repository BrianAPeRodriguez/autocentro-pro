package com.autocentro.service.impl;

import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.ZonaHoraria;
import com.autocentro.mapper.CuotaMapper;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.service.CobranzaService;
import com.autocentro.service.ParametroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CobranzaServiceImpl implements CobranzaService {

    private final CuotaRepository cuotaRepository;
    private final ParametroService parametroService;

    public CobranzaServiceImpl(CuotaRepository cuotaRepository, ParametroService parametroService) {
        this.cuotaRepository = cuotaRepository;
        this.parametroService = parametroService;
    }

    @Override
    public int marcarCuotasVencidas() {
        List<Cuota> cuotas = cuotaRepository.findByEstadoAndFechaVencimientoBefore(EstadoCuota.ADEUDADA, ZonaHoraria.hoy());
        for (Cuota cuota : cuotas) {
            cuota.actualizarEstadoPorVencimiento();
        }
        return cuotas.size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaResponse> cuotasProximasAVencer() {
        int dias = parametroService.getEntero(ParametroService.DIAS_ANTICIPACION, 3);
        LocalDate hoy = ZonaHoraria.hoy();
        LocalDate hasta = hoy.plusDays(dias);
        return CuotaMapper.aResponse(
                cuotaRepository.findByEstadoAndFechaVencimientoBetween(EstadoCuota.ADEUDADA, hoy, hasta),
                tasaMoraDiaria());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaResponse> cuotasProximasAVencer(int diasAnticipacion) {
        LocalDate hoy = ZonaHoraria.hoy();
        LocalDate hasta = hoy.plusDays(diasAnticipacion);
        return CuotaMapper.aResponse(
                cuotaRepository.findByEstadoAndFechaVencimientoBetween(EstadoCuota.ADEUDADA, hoy, hasta),
                tasaMoraDiaria());
    }

    private BigDecimal tasaMoraDiaria() {
        return parametroService.getDecimal(ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));
    }
}
