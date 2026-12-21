package com.autocentro.reporte;

import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.TipoVenta;
import com.autocentro.reporte.datos.FilaVenta;
import com.autocentro.reporte.datos.ReporteVentasDatos;
import com.autocentro.reporte.datos.ReporteVentasService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ReporteVentas implements ReporteDatos {

    private final ReporteVentasService reporteVentasService;

    public ReporteVentas(ReporteVentasService reporteVentasService) {
        this.reporteVentasService = reporteVentasService;
    }

    @Override
    public TipoReporte getTipo() {
        return TipoReporte.VENTAS;
    }

    @Override
    public ReporteDocumento generar(LocalDate desde, LocalDate hasta) {
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        ReporteVentasDatos datos = reporteVentasService.generar(desde, hasta);

        List<String> resumen = List.of(
                "Empresa: " + estilos.getNombreEmpresa(),
                "Periodo: " + estilos.formatearFecha(desde) + " al " + estilos.formatearFecha(hasta),
                "Cantidad de ventas: " + datos.cantidad(),
                "Subtotal: " + estilos.formatearMoneda(datos.totalSubtotal()),
                "Descuentos por pago de contado: " + estilos.formatearMoneda(datos.totalDescuento()),
                "Recargos Ahora 12: " + estilos.formatearMoneda(datos.totalRecargo()),
                "Total vendido: " + estilos.formatearMoneda(datos.total()));

        List<String> columnas = List.of("Comprobante", "Fecha", "Cliente", "Tipo", "Estado",
                "Subtotal", "Descuento", "Recargo", "Total");

        List<List<String>> filas = datos.filas().stream()
                .map(f -> aFila(f, estilos))
                .toList();

        return new ReporteDocumento(
                TipoReporte.VENTAS.getEtiqueta(),
                "Detalle de ventas con descuentos y recargos",
                resumen, columnas, filas, "Ventas");
    }

    private List<String> aFila(FilaVenta fila, EstilosReporte estilos) {
        return List.of(
                fila.comprobante() == null ? "" : fila.comprobante(),
                estilos.formatearFechaHora(fila.fecha()),
                fila.cliente(),
                etiquetaTipo(fila.tipoVenta()),
                etiquetaEstado(fila.estado()),
                estilos.formatearMoneda(fila.subtotal()),
                estilos.formatearMoneda(fila.descuento()),
                estilos.formatearMoneda(fila.recargo()),
                estilos.formatearMoneda(fila.total()));
    }

    private String etiquetaTipo(TipoVenta tipo) {
        if (tipo == TipoVenta.CONTADO) {
            return "Contado";
        }
        return tipo == TipoVenta.AHORA_12 ? "Ahora 12" : "";
    }

    private String etiquetaEstado(EstadoVenta estado) {
        if (estado == null) {
            return "";
        }
        return estado == EstadoVenta.CERRADA ? "Cerrada" : "Abierta";
    }
}