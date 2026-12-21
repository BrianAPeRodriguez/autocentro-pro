package com.autocentro.reporte.datos;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.Dinero;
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
class ReporteVentasServiceTest {

    // Se usa un rango de 2020 para no mezclarse con datos de otros tests.
    private static final LocalDate DESDE = LocalDate.of(2020, 1, 1);
    private static final LocalDate HASTA = LocalDate.of(2020, 1, 31);
    private static final LocalDateTime FECHA = LocalDateTime.of(2020, 1, 15, 10, 0);

    @Autowired
    private ReporteVentasService reporteVentasService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30999111", "Ana", "Gomez", null, null, null);
    }

    @Test
    void calculaDescuentoContadoRecargoAhora12YTotales() {
        ventaRepository.save(new Venta("RV-CONTADO", FECHA, cliente, TipoVenta.CONTADO,
                new BigDecimal("1000"), new BigDecimal("900")));
        ventaRepository.save(new Venta("RV-AHORA12", FECHA.plusHours(1), cliente, TipoVenta.AHORA_12,
                new BigDecimal("1000"), new BigDecimal("1120")));

        ReporteVentasDatos datosReporte = reporteVentasService.generar(DESDE, HASTA);

        assertEquals(2, datosReporte.cantidad());

        FilaVenta contado = datosReporte.filas().get(0);
        assertEquals("RV-CONTADO", contado.comprobante());
        assertEquals(Dinero.de("100"), contado.descuento());
        assertEquals(Dinero.cero(), contado.recargo());

        FilaVenta ahora12 = datosReporte.filas().get(1);
        assertEquals("RV-AHORA12", ahora12.comprobante());
        assertEquals(Dinero.cero(), ahora12.descuento());
        assertEquals(Dinero.de("120"), ahora12.recargo());

        assertEquals(Dinero.de("2000"), datosReporte.totalSubtotal());
        assertEquals(Dinero.de("100"), datosReporte.totalDescuento());
        assertEquals(Dinero.de("120"), datosReporte.totalRecargo());
        assertEquals(Dinero.de("2020"), datosReporte.total());
    }

    @Test
    void rangoSinVentasDevuelveReporteVacioConTotalesEnCero() {
        ReporteVentasDatos datosReporte = reporteVentasService.generar(
                LocalDate.of(2019, 1, 1), LocalDate.of(2019, 1, 31));

        assertTrue(datosReporte.filas().isEmpty());
        assertEquals(Dinero.cero(), datosReporte.total());
    }

    @Test
    void fechaDesdePosteriorAHastaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> reporteVentasService.generar(HASTA, DESDE));
    }

    @Test
    void fechasNulasLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> reporteVentasService.generar(null, HASTA));
    }
}