package com.autocentro.reporte;

import com.autocentro.reporte.datos.FilaRotacion;
import com.autocentro.reporte.datos.ReporteRotacionDatos;
import com.autocentro.reporte.datos.ReporteRotacionService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReporteRotacion implements ReporteDatos {

    private final ReporteRotacionService reporteRotacionService;

    public ReporteRotacion(ReporteRotacionService reporteRotacionService) {
        this.reporteRotacionService = reporteRotacionService;
    }

    @Override
    public TipoReporte getTipo() {
        return TipoReporte.ROTACION;
    }

    @Override
    public ReporteDocumento generar(LocalDate desde, LocalDate hasta) {
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        ReporteRotacionDatos datos = reporteRotacionService.generar(desde, hasta);

        List<String> resumen = new ArrayList<>();
        resumen.add("Empresa: " + estilos.getNombreEmpresa());
        resumen.add("Periodo: " + estilos.formatearFecha(desde) + " al " + estilos.formatearFecha(hasta));
        resumen.add("Items con movimiento: " + datos.cantidad());
        resumen.add("Unidades vendidas: " + datos.totalUnidades());
        resumen.add("Recaudacion total: " + estilos.formatearMoneda(datos.totalRecaudacion()));
        datos.masVendido().ifPresent(fila -> resumen.add(
                "Mas vendido: " + fila.nombre() + " (" + fila.unidades() + " unidades)"));
        datos.menosVendido().ifPresent(fila -> resumen.add(
                "Menos vendido: " + fila.nombre() + " (" + fila.unidades() + " unidades)"));

        List<String> columnas = List.of("Item", "Tipo", "Unidades", "Recaudacion", "Stock remanente");

        List<List<String>> filas = datos.filas().stream()
                .map(fila -> aFila(fila, estilos))
                .toList();

        return new ReporteDocumento(
                TipoReporte.ROTACION.getEtiqueta(),
                "Productos y servicios ordenados por unidades vendidas",
                resumen, columnas, filas, "Rotacion");
    }

    private List<String> aFila(FilaRotacion fila, EstilosReporte estilos) {
        return List.of(
                fila.nombre(),
                fila.tipo(),
                String.valueOf(fila.unidades()),
                estilos.formatearMoneda(fila.recaudacion()),
                fila.stockRemanente());
    }
}
