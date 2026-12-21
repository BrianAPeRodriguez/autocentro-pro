package com.autocentro.repository;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.DetalleVenta;
import com.autocentro.entity.ItemComercializable;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.entity.TipoCliente;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class DetalleVentaRepositoryTest {

    private static final LocalDateTime DESDE = LocalDateTime.of(2026, 3, 1, 0, 0);
    private static final LocalDateTime HASTA = LocalDateTime.of(2026, 3, 31, 23, 59);

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private VentaRepository ventaRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private ServicioTallerRepository servicioTallerRepository;
    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    private Cliente cliente;

    @BeforeEach
    void cargarCliente() {
        cliente = clienteRepository.save(new Cliente("30111222", "Ana", "Gomez",
                null, null, null, TipoCliente.PARTICULAR));
    }

    @Test
    void agrupaUnidadesYRecaudacionPorItemYOrdenaPorUnidades() {
        Producto filtro = producto("P-1", "Filtro de aceite", "100", 10);
        Producto bateria = producto("P-2", "Bateria", "500", 3);
        ServicioTaller alineado = servicio("S-1", "Alineado", "200");

        guardarVenta(DESDE.plusDays(9),
                detalle(filtro, 2, "100"), detalle(bateria, 1, "500"));
        guardarVenta(DESDE.plusDays(10),
                detalle(filtro, 3, "100"), detalle(alineado, 4, "200"));

        List<DetalleVentaRepository.ResumenRotacion> resumen =
                detalleVentaRepository.resumirRotacion(DESDE, HASTA);

        assertEquals(3, resumen.size());

        assertEquals("Filtro de aceite", resumen.get(0).getNombre());
        assertEquals(5L, resumen.get(0).getUnidades().longValue());
        assertEquals(0, new BigDecimal("500").compareTo(resumen.get(0).getRecaudacion()));

        assertEquals("Alineado", resumen.get(1).getNombre());
        assertEquals(4L, resumen.get(1).getUnidades().longValue());
        assertEquals(0, new BigDecimal("800").compareTo(resumen.get(1).getRecaudacion()));

        assertEquals("Bateria", resumen.get(2).getNombre());
        assertEquals(1L, resumen.get(2).getUnidades().longValue());
        assertEquals(0, new BigDecimal("500").compareTo(resumen.get(2).getRecaudacion()));
    }

    @Test
    void filtraPorRangoSemiabierto() {
        Producto filtro = producto("P-1", "Filtro de aceite", "100", 10);

        guardarVenta(LocalDateTime.of(2026, 3, 31, 23, 59), detalle(filtro, 5, "100"));
        guardarVenta(LocalDateTime.of(2026, 4, 1, 0, 0), detalle(filtro, 1, "100"));
        guardarVenta(LocalDateTime.of(2026, 4, 30, 23, 59), detalle(filtro, 1, "100"));
        guardarVenta(LocalDateTime.of(2026, 5, 1, 0, 0), detalle(filtro, 7, "100"));

        List<DetalleVentaRepository.ResumenRotacion> resumen =
                detalleVentaRepository.resumirRotacion(
                        LocalDateTime.of(2026, 4, 1, 0, 0),
                        LocalDateTime.of(2026, 5, 1, 0, 0));

        assertEquals(1, resumen.size());
        assertEquals(2L, resumen.get(0).getUnidades().longValue());
    }

    @Test
    void sinVentasEnElRangoDevuelveListaVacia() {
        producto("P-1", "Filtro de aceite", "100", 10);

        List<DetalleVentaRepository.ResumenRotacion> resumen =
                detalleVentaRepository.resumirRotacion(
                        LocalDateTime.of(2027, 1, 1, 0, 0),
                        LocalDateTime.of(2027, 2, 1, 0, 0));

        assertTrue(resumen.isEmpty());
    }

    private Producto producto(String codigo, String nombre, String precio, int stock) {
        return productoRepository.save(new Producto(codigo, nombre, "", new BigDecimal(precio),
                null, null, stock, 12));
    }

    private ServicioTaller servicio(String codigo, String nombre, String precio) {
        return servicioTallerRepository.save(new ServicioTaller(codigo, nombre, "",
                new BigDecimal(precio), 30, false));
    }

    private DetalleVenta detalle(ItemComercializable item, int cantidad, String precio) {
        BigDecimal precioUnitario = new BigDecimal(precio);
        return new DetalleVenta(null, item, cantidad, precioUnitario,
                precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
    }

    private void guardarVenta(LocalDateTime fecha, DetalleVenta... detalles) {
        Venta venta = new Venta("V-" + fecha, fecha, cliente, TipoVenta.CONTADO,
                BigDecimal.ZERO, BigDecimal.ZERO);
        for (DetalleVenta detalle : detalles) {
            venta.agregarDetalle(detalle);
        }
        ventaRepository.save(venta);
    }
}
