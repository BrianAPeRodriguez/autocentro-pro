package com.autocentro.reporte.datos;

import com.autocentro.entity.Dinero;
import com.autocentro.entity.ItemComercializable;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.repository.DetalleVentaRepository;
import com.autocentro.repository.ItemComercializableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Reúne los datos del Reporte de Rotación: unidades vendidas y recaudación por
 * producto o servicio del catálogo, con el stock remanente de cada producto.
 */
@Service
public class ReporteRotacionService {

    private static final String TIPO_PRODUCTO = "Producto";
    private static final String TIPO_SERVICIO = "Servicio";
    private static final String SIN_DATO = "-";

    private final DetalleVentaRepository detalleVentaRepository;
    private final ItemComercializableRepository itemComercializableRepository;

    public ReporteRotacionService(DetalleVentaRepository detalleVentaRepository,
                                  ItemComercializableRepository itemComercializableRepository) {
        this.detalleVentaRepository = detalleVentaRepository;
        this.itemComercializableRepository = itemComercializableRepository;
    }

    @Transactional(readOnly = true)
    public ReporteRotacionDatos generar(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe indicar las fechas desde y hasta");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }

        List<DetalleVentaRepository.ResumenRotacion> resumen =
                detalleVentaRepository.resumirRotacion(
                        desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());

        Map<UUID, ItemComercializable> items = itemsDe(resumen);

        List<FilaRotacion> filas = resumen.stream()
                .map(r -> aFila(r, items.get(r.getItemId())))
                .toList();

        long totalUnidades = filas.stream().mapToLong(FilaRotacion::unidades).sum();
        BigDecimal totalRecaudacion = filas.stream()
                .map(FilaRotacion::recaudacion)
                .reduce(Dinero.cero(), BigDecimal::add);

        return new ReporteRotacionDatos(
                desde, hasta, filas, totalUnidades, Dinero.normalizar(totalRecaudacion));
    }

    private Map<UUID, ItemComercializable> itemsDe(List<DetalleVentaRepository.ResumenRotacion> resumen) {
        List<UUID> ids = resumen.stream()
                .map(DetalleVentaRepository.ResumenRotacion::getItemId)
                .toList();
        return itemComercializableRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(ItemComercializable::getId, Function.identity()));
    }

    private FilaRotacion aFila(DetalleVentaRepository.ResumenRotacion resumen, ItemComercializable item) {
        String nombre = resumen.getNombre() == null ? SIN_DATO : resumen.getNombre();
        long unidades = resumen.getUnidades() == null ? 0L : resumen.getUnidades();
        BigDecimal recaudacion = resumen.getRecaudacion() == null
                ? Dinero.cero()
                : Dinero.normalizar(resumen.getRecaudacion());

        if (item instanceof Producto producto) {
            return new FilaRotacion(nombre, TIPO_PRODUCTO, unidades, recaudacion,
                    String.valueOf(producto.getStock()));
        }
        if (item instanceof ServicioTaller) {
            return new FilaRotacion(nombre, TIPO_SERVICIO, unidades, recaudacion, SIN_DATO);
        }
        return new FilaRotacion(nombre, SIN_DATO, unidades, recaudacion, SIN_DATO);
    }
}
