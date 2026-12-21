package com.autocentro.service.impl;

import com.autocentro.dto.request.ItemPedidoRequest;
import com.autocentro.dto.request.VentaRequest;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.DetalleVenta;
import com.autocentro.entity.Dinero;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.ItemComercializable;
import com.autocentro.entity.Producto;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.entity.ZonaHoraria;
import com.autocentro.exception.ClienteInhabilitadoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.mapper.VentaMapper;
import com.autocentro.repository.ClienteRepository;
import com.autocentro.repository.ItemComercializableRepository;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.ParametroService;
import com.autocentro.service.StockService;
import com.autocentro.service.VentaService;
import com.autocentro.service.pago.CalculadoraPago;
import com.autocentro.service.pago.CuotaCalculada;
import com.autocentro.service.pago.PagoContado;
import com.autocentro.service.pago.PagoFinanciado;
import com.autocentro.service.pago.ResultadoPago;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@Transactional
public class VentaServiceImpl implements VentaService {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ItemComercializableRepository itemRepository;
    private final StockService stockService;
    private final ParametroService parametroService;

    public VentaServiceImpl(VentaRepository ventaRepository, ClienteRepository clienteRepository,
                            ItemComercializableRepository itemRepository, StockService stockService,
                            ParametroService parametroService) {
        this.ventaRepository = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.itemRepository = itemRepository;
        this.stockService = stockService;
        this.parametroService = parametroService;
    }

    @Override
    public VentaResponse registrarVentaContado(VentaRequest request) {
        BigDecimal descuento = fraccion(ParametroService.DESCUENTO_CONTADO, "10");
        CalculadoraPago estrategia = new PagoContado(descuento);
        return registrarVenta(request, TipoVenta.CONTADO, estrategia);
    }

    @Override
    public VentaResponse registrarVentaFinanciada(VentaRequest request) {
        BigDecimal recargo = fraccion(ParametroService.RECARGO_AHORA_12, "20");
        CalculadoraPago estrategia = new PagoFinanciado(recargo);
        return registrarVenta(request, TipoVenta.AHORA_12, estrategia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> historialDeCliente(UUID clienteId) {
        return VentaMapper.aResponse(
                ventaRepository.findByClienteIdOrderByFechaRegistroDesc(clienteId), tasaMoraDiaria());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> ventasEntreFechas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }
        return VentaMapper.aResponse(
                ventaRepository.findByFechaRegistroBetween(desde.atStartOfDay(), hasta.atTime(23, 59, 59)),
                tasaMoraDiaria());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> ventasPorTipo(TipoVenta tipoVenta) {
        return VentaMapper.aResponse(ventaRepository.findByTipoVenta(tipoVenta), tasaMoraDiaria());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listar(LocalDate desde, LocalDate hasta, UUID clienteId, EstadoVenta estado) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }
        LocalDateTime desdeFecha = desde == null ? null : desde.atStartOfDay();
        // rango semiabierto: incluye el dia completo de "hasta"
        LocalDateTime hastaFecha = hasta == null ? null : hasta.plusDays(1).atStartOfDay();

        List<Venta> encontradas = ventaRepository.findAll().stream()
                .filter(venta -> dentroDelRango(venta, desdeFecha, hastaFecha))
                .filter(venta -> clienteId == null || venta.getCliente().getId().equals(clienteId))
                .filter(venta -> estado == null || venta.getEstadoVenta() == estado)
                .sorted(Comparator.comparing(Venta::getFechaRegistro).reversed())
                .toList();

        return VentaMapper.aResponse(encontradas, tasaMoraDiaria());
    }

    private boolean dentroDelRango(Venta venta, LocalDateTime desde, LocalDateTime hasta) {
        if (desde != null && venta.getFechaRegistro().isBefore(desde)) {
            return false;
        }
        return hasta == null || venta.getFechaRegistro().isBefore(hasta);
    }

    private VentaResponse registrarVenta(VentaRequest request, TipoVenta tipoVenta,
                                         CalculadoraPago estrategia) {
        if (request == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        UUID clienteId = request.getClienteId();
        List<ItemPedidoRequest> items = request.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La venta tiene que tener al menos un item");
        }

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", clienteId));
        if (!cliente.isHabilitado()) {
            throw new ClienteInhabilitadoException(
                    "El cliente con id " + clienteId + " esta inhabilitado para operar");
        }

        BigDecimal subtotal = Dinero.cero();
        List<DetalleVenta> detalles = new ArrayList<>();
        Map<UUID, Integer> cantidadPorProducto = new TreeMap<>();
        Map<UUID, Producto> productos = new TreeMap<>();

        for (ItemPedidoRequest pedido : items) {
            if (pedido.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad tiene que ser mayor a 0");
            }
            ItemComercializable item = itemRepository.findById(pedido.getItemId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Item", pedido.getItemId()));

            if (item instanceof Producto producto) {
                UUID id = producto.getId();
                int acumulado = cantidadPorProducto.getOrDefault(id, 0);
                cantidadPorProducto.put(id, acumulado + pedido.getCantidad());
                productos.put(id, producto);
            }

            BigDecimal precioUnitario = item.getPrecioBase();
            BigDecimal subtotalDetalle = Dinero.multiplicar(precioUnitario, pedido.getCantidad());
            subtotal = Dinero.sumar(subtotal, subtotalDetalle);
            detalles.add(new DetalleVenta(null, item, pedido.getCantidad(), precioUnitario, subtotalDetalle));
        }

        stockService.validarStock(productos, cantidadPorProducto);

        for (Map.Entry<UUID, Integer> entrada : cantidadPorProducto.entrySet()) {
            stockService.descontarStock(productos.get(entrada.getKey()), entrada.getValue());
        }

        ResultadoPago resultado = estrategia.calcular(subtotal);
        BigDecimal total = resultado.getTotal();

        Venta venta = new Venta(generarCodigoComprobante(), ZonaHoraria.ahora(), cliente,
                tipoVenta, subtotal, total);

        for (DetalleVenta detalle : detalles) {
            venta.agregarDetalle(detalle);
        }

        for (CuotaCalculada cuotaCalculada : resultado.getCuotas()) {
            Cuota cuota = new Cuota(venta, cuotaCalculada.getNumeroCuota(), cuotaCalculada.getImporte(),
                    cuotaCalculada.getFechaVencimiento(), EstadoCuota.ADEUDADA);
            venta.agregarCuota(cuota);
        }

        return VentaMapper.aResponse(ventaRepository.save(venta), tasaMoraDiaria());
    }

    private BigDecimal fraccion(String clave, String porDefecto) {
        BigDecimal porcentaje = parametroService.getDecimal(clave, new BigDecimal(porDefecto));
        return Dinero.de(porcentaje.divide(CIEN).toPlainString());
    }

    private BigDecimal tasaMoraDiaria() {
        return parametroService.getDecimal(ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));
    }

    private String generarCodigoComprobante() {
        return "VTA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
