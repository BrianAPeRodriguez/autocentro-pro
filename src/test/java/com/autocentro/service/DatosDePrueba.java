package com.autocentro.service;

import com.autocentro.dto.request.CategoriaRequest;
import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.request.ItemPedidoRequest;
import com.autocentro.dto.request.MarcaRequest;
import com.autocentro.dto.request.ProductoRequest;
import com.autocentro.dto.request.ServicioTallerRequest;
import com.autocentro.dto.request.VentaRequest;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.entity.TipoCliente;
import com.autocentro.repository.ClienteRepository;
import com.autocentro.repository.ProductoRepository;
import com.autocentro.repository.ServicioTallerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

// Ayuda para los tests
@Component
public class DatosDePrueba {

    @Autowired
    private ClienteService clienteService;
    @Autowired
    private CatalogoService catalogoService;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private ServicioTallerRepository servicioTallerRepository;

    public Cliente cliente(String dni, String nombre, String apellido, String telefono,
                           String email, String direccion) {
        UUID id = clienteService.registrar(new ClienteRequest(dni, nombre, apellido, telefono,
                email, direccion, TipoCliente.PARTICULAR)).getId();
        return clienteRepository.findById(id).get();
    }

    public Producto producto(String codigo, String nombre, String precio, int stock,
                             String categoria, String marca) {
        UUID categoriaId = catalogoService.guardarCategoria(new CategoriaRequest(categoria)).getId();
        UUID marcaId = catalogoService.guardarMarca(new MarcaRequest(marca)).getId();

        ProductoRequest request = new ProductoRequest();
        request.setCodigoReferencia(codigo);
        request.setNombre(nombre);
        request.setDescripcion("");
        request.setPrecioBase(new BigDecimal(precio));
        request.setMarcaId(marcaId);
        request.setCategoriaId(categoriaId);
        request.setStock(stock);
        request.setMesesGarantia(12);

        UUID id = catalogoService.guardarProducto(request).getId();
        return productoRepository.findById(id).get();
    }

    public ServicioTaller servicio(String codigo, String nombre, String precio, int duracion,
                                   boolean requiereEquipoEspecial) {
        ServicioTallerRequest request = new ServicioTallerRequest();
        request.setCodigoReferencia(codigo);
        request.setNombre(nombre);
        request.setDescripcion("");
        request.setPrecioBase(new BigDecimal(precio));
        request.setDuracionMinutos(duracion);
        request.setRequiereEquipoEspecial(requiereEquipoEspecial);

        UUID id = catalogoService.guardarServicio(request).getId();
        return servicioTallerRepository.findById(id).get();
    }
    // arma un item de un pedido
    public static ItemPedidoRequest item(UUID itemId, int cantidad) {
        return new ItemPedidoRequest(itemId, cantidad);
    }

    // arma el pedido de venta de un cliente con uno o mas items
    public static VentaRequest pedido(UUID clienteId, ItemPedidoRequest... items) {
        return new VentaRequest(clienteId, new ArrayList<>(Arrays.asList(items)));
    }
}