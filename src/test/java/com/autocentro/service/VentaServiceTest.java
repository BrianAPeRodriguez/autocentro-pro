package com.autocentro.service;

import com.autocentro.dto.request.VentaRequest;
import com.autocentro.dto.response.CuotaResponse;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.entity.TipoVenta;
import com.autocentro.exception.ClienteInhabilitadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.exception.StockInsuficienteException;
import com.autocentro.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class VentaServiceTest {

    @Autowired
    private VentaService ventaService;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;
    private Producto bateria;
    private ServicioTaller alineacion;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30111222", "Ana", "Gomez", "3884111111", "ana@mail.com", "Jujuy");
        bateria = datos.producto("BAT-60", "Bateria 60Ah", "1000", 10, "Baterias", "Moura");
        alineacion = datos.servicio("SRV-ALI", "Alineacion 3D", "5000", 60, true);
    }

    @Test
    void ventaDeContadoAplicaDescuentoDescuentaStockYGeneraUnaCuota() {
        VentaResponse venta = ventaService.registrarVentaContado(
                pedido(cliente.getId(), item(bateria.getId(), 2)));

        assertEquals(TipoVenta.CONTADO, venta.getTipoVenta());
        assertMonto("2000.00", venta.getSubtotal());
        assertMonto("1800.00", venta.getTotal());   // 10% de descuento
        assertEquals(8, bateria.getStock());
        assertEquals(1, venta.getCuotas().size());
        assertEquals(1, venta.getCuotas().get(0).getNumeroCuota());
        assertMonto("1800.00", venta.getCuotas().get(0).getImporte());
        assertEquals(EstadoCuota.ADEUDADA, venta.getCuotas().get(0).getEstado());
    }

    @Test
    void ventaFinanciadaAplicaRecargoYGeneraDoceCuotas() {
        VentaResponse venta = ventaService.registrarVentaFinanciada(
                pedido(cliente.getId(), item(bateria.getId(), 1), item(alineacion.getId(), 1)));

        assertEquals(TipoVenta.AHORA_12, venta.getTipoVenta());
        assertMonto("6000.00", venta.getSubtotal());
        assertMonto("7200.00", venta.getTotal());   // 20% de recargo
        assertEquals(2, venta.getDetalles().size());
        assertEquals(12, venta.getCuotas().size());
        for (CuotaResponse cuota : venta.getCuotas()) {
            assertMonto("600.00", cuota.getImporte());
            assertEquals(EstadoCuota.ADEUDADA, cuota.getEstado());
        }
        assertEquals(9, bateria.getStock());
    }

    @Test
    void siNoHayStockTiraExcepcion() {
        assertThrows(StockInsuficienteException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(cliente.getId(), item(bateria.getId(), 11))));

        assertEquals(10, bateria.getStock());
    }

    @Test
    void siElClienteNoExisteTiraExcepcion() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(UUID.randomUUID(), item(bateria.getId(), 1))));
    }

    @Test
    void noSePuedeVenderAClienteInhabilitado() {
        cliente.setHabilitado(false);
        clienteRepository.save(cliente);

        assertThrows(ClienteInhabilitadoException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(cliente.getId(), item(bateria.getId(), 1))));

        assertEquals(10, bateria.getStock());
        assertEquals(0, ventaService.historialDeCliente(cliente.getId()).size());
    }

    @Test
    void siElItemNoExisteTiraExcepcion() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> ventaService.registrarVentaFinanciada(
                        pedido(cliente.getId(), item(UUID.randomUUID(), 1))));
    }

    @Test
    void noSePuedeVenderSinItems() {
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVentaContado(pedido(cliente.getId())));
    }

    @Test
    void noSePuedeVenderCantidadCero() {
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVentaContado(
                        pedido(cliente.getId(), item(bateria.getId(), 0))));
    }

    @Test
    void consultasDeVentas() {
        ventaService.registrarVentaContado(pedido(cliente.getId(), item(alineacion.getId(), 1)));
        ventaService.registrarVentaFinanciada(pedido(cliente.getId(), item(alineacion.getId(), 1)));

        LocalDate hoy = LocalDate.now();
        assertEquals(2, ventaService.historialDeCliente(cliente.getId()).size());
        assertEquals(2, ventaService.ventasEntreFechas(hoy, hoy).size());
        assertEquals(1, ventaService.ventasPorTipo(TipoVenta.CONTADO).size());
        assertEquals(1, ventaService.ventasPorTipo(TipoVenta.AHORA_12).size());
    }

    @Test
    void rangoDeFechasAlReves() {
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.ventasEntreFechas(LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 1)));
    }

    private Producto crearProducto(String codigo, String nombre, int stock) {
        return datos.producto(codigo, nombre, "500", stock, "Cat " + codigo, "Marca " + codigo);
    }

    @Test
    void sinStockInformaCuantoFalta() {
        VentaRequest pedido = pedido(cliente.getId(), item(bateria.getId(), 15));

        StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
                () -> ventaService.registrarVentaContado(pedido));

        assertTrue(ex.getMessage().contains("Bateria 60Ah"));
        assertTrue(ex.getMessage().contains("disponible=10, solicitado=15, faltan=5"));
        assertEquals(10, bateria.getStock());
    }

    @Test
    void itemsRepetidosSeSumanAntesDeValidar() {
        VentaRequest pedido = pedido(cliente.getId(), item(bateria.getId(), 6), item(bateria.getId(), 6));

        StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
                () -> ventaService.registrarVentaContado(pedido));

        assertTrue(ex.getMessage().contains("solicitado=12"));
        assertEquals(10, bateria.getStock());
    }

    @Test
    void itemsRepetidosQueAlcanzanDescuentanLaSuma() {
        VentaRequest pedido = pedido(cliente.getId(), item(bateria.getId(), 5), item(bateria.getId(), 5));

        VentaResponse venta = ventaService.registrarVentaContado(pedido);

        assertEquals(2, venta.getDetalles().size());
        assertEquals(0, bateria.getStock());
    }

    @Test
    void informaTodasLasFaltasJuntas() {
        Producto aceite = crearProducto("ACE-1", "Aceite 5W30", 2);
        VentaRequest pedido = pedido(cliente.getId(), item(bateria.getId(), 15), item(aceite.getId(), 5));

        StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
                () -> ventaService.registrarVentaContado(pedido));

        assertEquals(2, ex.getFaltantes().size());
    }

    @Test
    void siUnProductoFallaNoSeDescuentaNingunoYNoSeGuardaLaVenta() {
        Producto aceite = crearProducto("ACE-2", "Aceite 10W40", 2);
        VentaRequest pedido = pedido(cliente.getId(), item(bateria.getId(), 3), item(aceite.getId(), 5));

        assertThrows(StockInsuficienteException.class,
                () -> ventaService.registrarVentaContado(pedido));

        assertEquals(10, bateria.getStock());
        assertEquals(2, aceite.getStock());
        assertEquals(0, ventaService.historialDeCliente(cliente.getId()).size());
    }

    private static void assertMonto(String esperado, BigDecimal actual) {
        assertEquals(0, new BigDecimal(esperado).compareTo(actual),
                "esperado " + esperado + " pero fue " + actual);
    }
}