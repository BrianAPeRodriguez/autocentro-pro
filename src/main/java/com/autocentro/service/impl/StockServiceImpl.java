package com.autocentro.service.impl;

import com.autocentro.entity.Producto;
import com.autocentro.exception.FaltanteStock;
import com.autocentro.exception.StockInsuficienteException;
import com.autocentro.repository.ProductoRepository;
import com.autocentro.service.StockService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    private final ProductoRepository productoRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public StockServiceImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public boolean hayStock(Producto producto, int cantidad) {
        return producto.getStock() >= cantidad;
    }

    @Override
    public void validarStock(Map<UUID, Producto> productos, Map<UUID, Integer> cantidades) {
        List<FaltanteStock> faltantes = new ArrayList<>();
        entityManager.flush();

        for (Map.Entry<UUID, Producto> entrada : productos.entrySet()) {
            Producto producto = entrada.getValue();
            entityManager.refresh(producto, LockModeType.PESSIMISTIC_WRITE);

            int pedido = cantidades.get(entrada.getKey());
            if (producto.getStock() < pedido) {
                faltantes.add(new FaltanteStock(producto.getNombre(), producto.getStock(), pedido));
            }
        }

        if (!faltantes.isEmpty()) {
            throw new StockInsuficienteException(faltantes);
        }
    }

    @Override
    public void descontarStock(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad tiene que ser mayor a 0");
        }
        if (!hayStock(producto, cantidad)) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), cantidad);
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }

    @Override
    public void reponerStock(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad tiene que ser mayor a 0");
        }
        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> productosConStockCritico() {
        return productoRepository.findByStockLessThanEqual(STOCK_CRITICO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> productosBajoElUmbral(int umbral) {
        return productoRepository.findByStockLessThanEqual(umbral);
    }
}
