package com.autocentro.service;

import com.autocentro.entity.Categoria;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Marca;
import com.autocentro.entity.Producto;
import com.autocentro.exception.StockInsuficienteException;
import com.autocentro.repository.CategoriaRepository;
import com.autocentro.repository.ClienteRepository;
import com.autocentro.repository.MarcaRepository;
import com.autocentro.repository.ProductoRepository;
import com.autocentro.repository.VentaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.autocentro.service.DatosDePrueba.item;
import static com.autocentro.service.DatosDePrueba.pedido;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Sin @Transactional a proposito: tiene que guardar de verdad para que dos hilos compitan
@SpringBootTest
class VentaConcurrenciaTest {

    @Autowired
    private VentaService ventaService;
    @Autowired
    private DatosDePrueba datos;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private MarcaRepository marcaRepository;
    @Autowired
    private VentaRepository ventaRepository;

    private Cliente cliente;
    private Producto producto;
    private Categoria categoria;
    private Marca marca;

    @AfterEach
    void limpiar() {
        if (cliente != null) {
            ventaRepository.deleteAll(ventaRepository.findByClienteIdOrderByFechaRegistroDesc(cliente.getId()));
        }
        if (producto != null) {
            productoRepository.deleteById(producto.getId());
        }
        if (categoria != null) {
            categoriaRepository.deleteById(categoria.getId());
        }
        if (marca != null) {
            marcaRepository.deleteById(marca.getId());
        }
        if (cliente != null) {
            clienteRepository.deleteById(cliente.getId());
        }
    }

    @Test
    void dosVentasSimultaneasSobreLaUltimaUnidadNoSobrevenden() throws Exception {
        cliente = datos.cliente("30999888", "Luis", "Perez", "3884222222", "luis@mail.com", "Jujuy");
        producto = datos.producto("CONC-1", "Producto ultima unidad", "100", 1,
                "Concurrencia", "MarcaConcurrencia");
        categoria = producto.getCategoria();
        marca = producto.getMarca();

        final Cliente clienteFinal = cliente;
        final Producto productoFinal = producto;
        CountDownLatch salida = new CountDownLatch(1);

        Callable<Boolean> intentoDeVenta = () -> {
            salida.await();
                       try {
                ventaService.registrarVentaContado(
                        pedido(clienteFinal.getId(), item(productoFinal.getId(), 1)));
                return true;
            } catch (StockInsuficienteException sinStock) {
                assertNotNull(sinStock.getFaltantes());
                return false;
            }
        };

        ExecutorService hilos = Executors.newFixedThreadPool(2);
        Future<Boolean> venta1 = hilos.submit(intentoDeVenta);
        Future<Boolean> venta2 = hilos.submit(intentoDeVenta);
        salida.countDown();

        int exitosas = 0;
        if (venta1.get()) {
            exitosas++;
        }
        if (venta2.get()) {
            exitosas++;
        }
        hilos.shutdown();

        assertEquals(1, exitosas);
        assertEquals(0, productoRepository.findById(productoFinal.getId()).get().getStock());
    }
}