package com.autocentro.reporte;

import com.autocentro.reporte.datos.FilaMora;
import com.autocentro.reporte.datos.ReporteMoraDatos;
import com.autocentro.reporte.datos.ReporteMoraService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ReporteMora implements ReporteDatos {

    private final ReporteMoraService reporteMoraService;

    public ReporteMora(ReporteMoraService reporteMoraService) {
        this.reporteMoraService = reporteMoraService;
    }

    @Override
    public TipoReporte getTipo() {
        return TipoReporte.MORA;
    }

    @Override
    public ReporteDocumento generar(LocalDate desde, LocalDate hasta) {
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        ReporteMoraDatos datos = reporteMoraService.generar();

        List<String> resumen = List.of(
                "Empresa: " + estilos.getNombreEmpresa(),
                "Fecha de corte: " + estilos.formatearFecha(datos.fechaCorte()),
                "Tasa de mora: " + datos.tasaMoraDiaria().stripTrailingZeros().toPlainString() + " % diario",
                "Cuotas en mora: " + datos.cantidad(),
                "Importe adeudado: " + estilos.formatearMoneda(datos.totalImporte()),
                "Mora acumulada: " + estilos.formatearMoneda(datos.totalMora()),
                "Total a cobrar: " + estilos.formatearMoneda(datos.totalConMora()));

        List<String> columnas = List.of("Cliente", "Comprobante", "Cuota", "Vencimiento",
                "Dias de mora", "Importe", "Mora", "Total con mora");

        List<List<String>> filas = datos.filas().stream()
                .map(f -> aFila(f, estilos))
                .toList();

        return new ReporteDocumento(
                TipoReporte.MORA.getEtiqueta(),
                "Cuotas vencidas e impagas al dia de la fecha",
                resumen, columnas, filas, "Mora");
    }

    private List<String> aFila(FilaMora fila, EstilosReporte estilos) {
        return List.of(
                fila.cliente(),
                fila.comprobante() == null ? "" : fila.comprobante(),
                String.valueOf(fila.numeroCuota()),
                estilos.formatearFecha(fila.vencimiento()),
                String.valueOf(fila.diasMora()),
                estilos.formatearMoneda(fila.importe()),
                estilos.formatearMoneda(fila.mora()),
                estilos.formatearMoneda(fila.importeConMora()));
    }
}