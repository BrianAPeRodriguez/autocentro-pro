package com.autocentro.reporte.datos;

import com.autocentro.entity.Dinero;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Reúne los datos del Reporte de Ventas: detalle por venta, descuento por pago
 * de contado, recargo del plan Ahora 12 y totales.
 */
@Service
public class ReporteVentasService {

    private final VentaRepository ventaRepository;

    public ReporteVentasService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public ReporteVentasDatos generar(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe indicar las fechas desde y hasta");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }

        List<Venta> ventas = ventaRepository.findByFechaRegistroBetween(
                desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));

        List<FilaVenta> filas = ventas.stream()
                .sorted(Comparator.comparing(Venta::getFechaRegistro))
                .map(this::aFila)
                .toList();

        return new ReporteVentasDatos(
                desde,
                hasta,
                filas,
                sumar(filas, FilaVenta::subtotal),
                sumar(filas, FilaVenta::descuento),
                sumar(filas, FilaVenta::recargo),
                sumar(filas, FilaVenta::total));
    }

    private FilaVenta aFila(Venta venta) {
        BigDecimal subtotal = Dinero.normalizar(venta.getSubtotal());
        BigDecimal total = Dinero.normalizar(venta.getTotal());

        BigDecimal descuento = Dinero.cero();
        BigDecimal recargo = Dinero.cero();
        if (venta.getTipoVenta() == TipoVenta.CONTADO) {
            descuento = subtotal.subtract(total).max(BigDecimal.ZERO);
        } else if (venta.getTipoVenta() == TipoVenta.AHORA_12) {
            recargo = total.subtract(subtotal).max(BigDecimal.ZERO);
        }

        return new FilaVenta(
                venta.getCodigoComprobante(),
                venta.getFechaRegistro(),
                FormatoCliente.nombreCompleto(venta.getCliente()),
                venta.getTipoVenta(),
                venta.getEstadoVenta(),
                subtotal,
                Dinero.normalizar(descuento),
                Dinero.normalizar(recargo),
                total);
    }

    private BigDecimal sumar(List<FilaVenta> filas, Function<FilaVenta, BigDecimal> campo) {
        return filas.stream()
                .map(campo)
                .reduce(Dinero.cero(), BigDecimal::add);
    }
}