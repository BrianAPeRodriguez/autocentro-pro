package com.autocentro.repository;

import com.autocentro.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    List<Producto> findByCategoriaId(UUID categoriaId);

    List<Producto> findByMarcaId(UUID marcaId);

    List<Producto> findByPrecioBaseBetween(BigDecimal precioMinimo, BigDecimal precioMaximo);

    List<Producto> findByStockLessThanEqual(int umbral);
}