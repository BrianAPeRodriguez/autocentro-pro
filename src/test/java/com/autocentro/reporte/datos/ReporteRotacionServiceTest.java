package com.autocentro.reporte.datos;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.DetalleVenta;
import com.autocentro.entity.Dinero;
import com.autocentro.entity.ItemComercializable;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.DatosDePrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ReporteRotacionServiceTest {

    // Se usa un rango de 2021 para no mezclarse con datos de otros tests.
    private static final LocalDate DESDE = LocalDate.of(2021, 1, 1);
    private static final LocalDate HASTA = LocalDate.of(2021, 1, 31);
    private static final LocalDateTime FECHA = LocalDateTime.of(2021, 1, 15, 10, 0);

    @Autowired
    private ReporteRotacionService reporteRotacionService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;
    private Producto producto;
    private ServicioTaller servicio;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30887766", "Bruno", "Sosa", null, null, null);
        producto = datos.producto("RR-P1", "Filtro de aceite", "100", 10, "Repuestos", "Moto");
        servicio = datos.servicio("RR-S1", "Alineado", "200", 30, false);
    }

    @Test
    void armaFilasConUnidadesRecaudacionTipoYStock() {
        guardarVenta("RR-V1", detalle(producto, 2, "100"), detalle(servicio, 1, "200"));
        guardarVenta("RR-V2", detalle(producto, 3, "100"));

        ReporteRotacionDatos datosReporte = reporteRotacionService.generar(DESDE, HASTA);

        assertEquals(2, datosReporte.cantidad());

        FilaRotacion filaProducto = datosReporte.filas().get(0);
        assertEquals("Filtro de aceite", filaProducto.nombre());
        assertEquals("Producto", filaProducto.tipo());
        assertEquals(5L, filaProducto.unidades());
        assertEquals(Dinero.de("500"), filaProducto.recaudacion());
        assertEquals("10", filaProducto.stockRemanente());

        FilaRotacion filaServicio = datosReporte.filas().get(1);
        assertEquals("Alineado", filaServicio.nombre());
        assertEquals("Servicio", filaServicio.tipo());
        assertEquals(1L, filaServicio.unidades());
        assertEquals(Dinero.de("200"), filaServicio.recaudacion());
        assertEquals("-", filaServicio.stockRemanente());
    }

    @Test
    void ordenaPorUnidadesYCalculaTotalesMasYMenosVendido() {
        Producto masVendido = datos.producto("RR-P2", "Bateria", "500", 3, "Electricas", "Moto");
        Producto menosVendido = datos.producto("RR-P3", "Bujia", "50", 40, "Electricas", "Moto");

        guardarVenta("RR-V3", detalle(masVendido, 7, "500"), detalle(producto, 4, "100"),
                detalle(menosVendido, 2, "50"));

        ReporteRotacionDatos datosReporte = reporteRotacionService.generar(DESDE, HASTA);

        assertEquals(3, datosReporte.cantidad());
        assertEquals("Bateria", datosReporte.filas().get(0).nombre());
        assertEquals("Bujia", datosReporte.filas().get(2).nombre());

        assertEquals(13L, datosReporte.totalUnidades());
        assertEquals(Dinero.de("4000"), datosReporte.totalRecaudacion());

        assertTrue(datosReporte.masVendido().isPresent());
        assertEquals("Bateria", datosReporte.masVendido().get().nombre());
        assertEquals(7L, datosReporte.masVendido().get().unidades());

        assertTrue(datosReporte.menosVendido().isPresent());
        assertEquals("Bujia", datosReporte.menosVendido().get().nombre());
        assertEquals(2L, datosReporte.menosVendido().get().unidades());
    }

    @Test
    void rangoSinVentasDevuelveReporteVacioConTotalesEnCero() {
        ReporteRotacionDatos datosReporte = reporteRotacionService.generar(
                LocalDate.of(2019, 1, 1), LocalDate.of(2019, 1, 31));

        assertTrue(datosReporte.filas().isEmpty());
        assertEquals(0L, datosReporte.totalUnidades());
        assertEquals(Dinero.cero(), datosReporte.totalRecaudacion());
        assertTrue(datosReporte.masVendido().isEmpty());
        assertTrue(datosReporte.menosVendido().isEmpty());
    }

    @Test
    void fechaDesdePosteriorAHastaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> reporteRotacionService.generar(HASTA, DESDE));
    }

    @Test
    void fechasNulasLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> reporteRotacionService.generar(null, HASTA));
        assertThrows(IllegalArgumentException.class,
                () -> reporteRotacionService.generar(DESDE, null));
    }

    private DetalleVenta detalle(ItemComercializable item, int cantidad, String precioUnitario) {
        BigDecimal precio = new BigDecimal(precioUnitario);
        return new DetalleVenta(null, item, cantidad, precio,
                precio.multiply(BigDecimal.valueOf(cantidad)));
    }

    private Venta guardarVenta(String codigo, DetalleVenta... detalles) {
        Venta venta = new Venta(codigo, FECHA, cliente, TipoVenta.CONTADO,
                new BigDecimal("1000"), new BigDecimal("1000"));
        for (DetalleVenta detalle : detalles) {
            venta.agregarDetalle(detalle);
        }
        return ventaRepository.save(venta);
    }
}
