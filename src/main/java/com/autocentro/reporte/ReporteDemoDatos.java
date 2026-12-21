package com.autocentro.reporte;

import com.autocentro.entity.ZonaHoraria;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class ReporteDemoDatos implements ReporteDatos {

    @Override
    public TipoReporte getTipo() {
        return TipoReporte.DEMO;
    }

    @Override
    public ReporteDocumento generar(LocalDate desde, LocalDate hasta) {
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        List<String> resumen = List.of(
                "Empresa: " + estilos.getNombreEmpresa(),
                "Generado: " + estilos.formatearFechaHora(ZonaHoraria.ahora()),
                "Modo: demostracion del motor de reportes");
        List<String> columnas = List.of("Concepto", "Cantidad", "Importe");
        List<List<String>> filas = List.of(
                List.of("Ventas de contado", "3", estilos.formatearMoneda(new BigDecimal("150000"))),
                List.of("Ventas Ahora 12", "2", estilos.formatearMoneda(new BigDecimal("240000"))),
                List.of("Servicios de taller", "5", estilos.formatearMoneda(new BigDecimal("75000"))));
        return new ReporteDocumento(
                "Reporte de demostracion",
                "Datos de ejemplo para validar el esqueleto del motor de reportes",
                resumen, columnas, filas, "Demostracion");
    }
}
