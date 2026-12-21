package com.autocentro.reporte.datos;

import com.autocentro.entity.Cuota;
import com.autocentro.entity.Dinero;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.ZonaHoraria;
import com.autocentro.repository.CuotaRepository;
import com.autocentro.service.ParametroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Reúne los datos del Reporte de Mora: cuotas vencidas e impagas, con sus días
 * de atraso, la mora calculada y el importe final a cobrar.
 */
@Service
public class ReporteMoraService {

    private final CuotaRepository cuotaRepository;
    private final ParametroService parametroService;

    public ReporteMoraService(CuotaRepository cuotaRepository, ParametroService parametroService) {
        this.cuotaRepository = cuotaRepository;
        this.parametroService = parametroService;
    }

    @Transactional(readOnly = true)
    public ReporteMoraDatos generar() {
        LocalDate hoy = ZonaHoraria.hoy();
        BigDecimal tasa = parametroService.getDecimal(
                ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));

        List<Cuota> cuotas = new ArrayList<>();
        cuotas.addAll(cuotaRepository.findByEstadoAndFechaVencimientoBefore(EstadoCuota.ADEUDADA, hoy));
        cuotas.addAll(cuotaRepository.findByEstadoAndFechaVencimientoBefore(EstadoCuota.VENCIDA, hoy));

        List<FilaMora> filas = cuotas.stream()
                .map(c -> aFila(c, tasa))
                .sorted(Comparator.comparingLong(FilaMora::diasMora).reversed())
                .toList();

        return new ReporteMoraDatos(
                hoy,
                tasa,
                filas,
                sumar(filas, FilaMora::importe),
                sumar(filas, FilaMora::mora),
                sumar(filas, FilaMora::importeConMora));
    }

    private FilaMora aFila(Cuota cuota, BigDecimal tasa) {
        return new FilaMora(
                FormatoCliente.nombreCompleto(cuota.getVenta().getCliente()),
                cuota.getVenta().getCodigoComprobante(),
                cuota.getNumeroCuota(),
                cuota.getFechaVencimiento(),
                cuota.diasMora(),
                Dinero.normalizar(cuota.getImporte()),
                cuota.calcularMora(tasa),
                cuota.importeConMora(tasa));
    }

    private BigDecimal sumar(List<FilaMora> filas, Function<FilaMora, BigDecimal> campo) {
        return filas.stream()
                .map(campo)
                .reduce(Dinero.cero(), BigDecimal::add);
    }
}