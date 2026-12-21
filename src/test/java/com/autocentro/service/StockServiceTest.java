package com.autocentro.service;

import com.autocentro.entity.Producto;
import com.autocentro.exception.StockInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class StockServiceTest {

    @Autowired
    private StockService stockService;

    @Autowired
    private DatosDePrueba datos;

    private Producto bateria;

    @BeforeEach
    void crearProducto() {
        bateria = datos.producto("BAT-60", "Bateria 60Ah", "120000", 10, "Baterias", "Moura");
    }

    @Test
    void descuentaElStock() {
        stockService.descontarStock(bateria, 3);

        assertEquals(7, bateria.getStock());
    }

    @Test
    void sePuedeDescontarTodoElStock() {
        stockService.descontarStock(bateria, 10);

        assertEquals(0, bateria.getStock());
    }

    @Test
    void siPidenMasDeLoQueHayTiraExcepcionYNoCambiaElStock() {
        assertThrows(StockInsuficienteException.class, () -> stockService.descontarStock(bateria, 11));

        assertEquals(10, bateria.getStock());
    }

    @Test
    void noPermiteCantidadesCeroONegativas() {
        assertThrows(IllegalArgumentException.class, () -> stockService.descontarStock(bateria, 0));
        assertThrows(IllegalArgumentException.class, () -> stockService.reponerStock(bateria, -2));
    }

    @Test
    void reponeElStock() {
        stockService.reponerStock(bateria, 5);

        assertEquals(15, bateria.getStock());
    }

    @Test
    void hayStockDevuelveTrueOFalse() {
        assertTrue(stockService.hayStock(bateria, 10));
        assertFalse(stockService.hayStock(bateria, 11));
    }

    @Test
    void listaLosProductosConStockCritico() {
        stockService.descontarStock(bateria, 8);

        List<Producto> criticos = stockService.productosConStockCritico();

        assertEquals(1, criticos.size());
        assertEquals("BAT-60", criticos.get(0).getCodigoReferencia());
        assertEquals(0, stockService.productosBajoElUmbral(1).size());
    }
}
