package com.autocentro.service;

import com.autocentro.dto.request.CategoriaRequest;
import com.autocentro.dto.request.MarcaRequest;
import com.autocentro.dto.request.ProductoRequest;
import com.autocentro.dto.request.ServicioTallerRequest;
import com.autocentro.dto.response.CategoriaResponse;
import com.autocentro.dto.response.MarcaResponse;
import com.autocentro.dto.response.ProductoResponse;
import com.autocentro.dto.response.ServicioTallerResponse;
import com.autocentro.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class CatalogoServiceTest {

    @Autowired
    private CatalogoService catalogoService;

    private CategoriaResponse categoria;
    private MarcaResponse marca;

    @BeforeEach
    void cargarDatos() {
        categoria = catalogoService.guardarCategoria(new CategoriaRequest("Baterias"));
        marca = catalogoService.guardarMarca(new MarcaRequest("Moura"));
    }

    private ProductoRequest producto(String codigo, String precio, int stock) {
        ProductoRequest request = new ProductoRequest();
        request.setCodigoReferencia(codigo);
        request.setNombre("Producto " + codigo);
        request.setDescripcion("");
        request.setPrecioBase(new BigDecimal(precio));
        request.setMarcaId(marca.getId());
        request.setCategoriaId(categoria.getId());
        request.setStock(stock);
        request.setMesesGarantia(12);
        return request;
    }

    private ServicioTallerRequest servicio(String codigo, String precio, int duracion) {
        ServicioTallerRequest request = new ServicioTallerRequest();
        request.setCodigoReferencia(codigo);
        request.setNombre("Servicio " + codigo);
        request.setDescripcion("");
        request.setPrecioBase(new BigDecimal(precio));
        request.setDuracionMinutos(duracion);
        request.setRequiereEquipoEspecial(false);
        return request;
    }

    @Test
    void categoriaYMarcaConElMismoNombreNoSeDuplican() {
        CategoriaResponse otra = catalogoService.guardarCategoria(new CategoriaRequest("baterias"));
        MarcaResponse otraMarca = catalogoService.guardarMarca(new MarcaRequest("MOURA"));

        assertEquals(categoria.getId(), otra.getId());
        assertEquals(marca.getId(), otraMarca.getId());
    }

    @Test
    void noPermiteNombreVacioEnCategoriaOMarca() {
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.guardarCategoria(new CategoriaRequest(" ")));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.guardarMarca(new MarcaRequest(null)));
    }

    @Test
    void guardaUnProductoConSuMarcaYCategoria() {
        ProductoResponse respuesta = catalogoService.guardarProducto(producto("BAT-60", "1000", 10));

        assertEquals("BAT-60", respuesta.getCodigoReferencia());
        assertEquals(0, new BigDecimal("1000").compareTo(respuesta.getPrecioBase()));
        assertEquals("Moura", respuesta.getMarca().getNombre());
        assertEquals("Baterias", respuesta.getCategoria().getNombre());
        assertEquals(10, respuesta.getStock());
    }

    @Test
    void rechazaPrecioCeroOStockNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.guardarProducto(producto("A", "0", 5)));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.guardarProducto(producto("B", "100", -1)));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.guardarServicio(servicio("S", "0", 30)));
    }

    @Test
    void rechazaUnaMarcaOCategoriaQueNoExiste() {
        ProductoRequest sinMarca = producto("C", "100", 5);
        sinMarca.setMarcaId(UUID.randomUUID());
        ProductoRequest sinCategoria = producto("D", "100", 5);
        sinCategoria.setCategoriaId(UUID.randomUUID());

        assertThrows(RecursoNoEncontradoException.class, () -> catalogoService.guardarProducto(sinMarca));
        assertThrows(RecursoNoEncontradoException.class, () -> catalogoService.guardarProducto(sinCategoria));
    }

    @Test
    void filtraProductosPorCategoriaMarcaYPrecio() {
        catalogoService.guardarProducto(producto("P1", "1000", 5));
        catalogoService.guardarProducto(producto("P2", "5000", 5));

        assertEquals(2, catalogoService.productosPorCategoria(categoria.getId()).size());
        assertEquals(2, catalogoService.productosPorMarca(marca.getId()).size());
        assertEquals(1, catalogoService.productosPorRangoDePrecio(
                new BigDecimal("900"), new BigDecimal("2000")).size());
    }

    @Test
    void elRangoDePreciosTieneQueSerValido() {
        assertThrows(IllegalArgumentException.class, () -> catalogoService.productosPorRangoDePrecio(
                new BigDecimal("500"), new BigDecimal("100")));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoService.productosPorRangoDePrecio(null, new BigDecimal("100")));
    }

    @Test
    void guardaYBuscaServicios() {
        ServicioTallerResponse respuesta = catalogoService.guardarServicio(servicio("ALI", "5000", 60));

        assertEquals(60, respuesta.getDuracionMinutos());
        assertEquals(1, catalogoService.serviciosPorNombre("servicio").size());
        assertEquals(1, catalogoService.serviciosPorDuracion(30, 90).size());
        assertEquals(0, catalogoService.serviciosPorDuracion(100, 200).size());
    }
}