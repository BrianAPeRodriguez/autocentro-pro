package com.autocentro.service;

import com.autocentro.entity.Producto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface StockService {

    int STOCK_CRITICO = 5;

    boolean hayStock(Producto producto, int cantidad);

    void validarStock(Map<UUID, Producto> productos, Map<UUID, Integer> cantidades);

    void descontarStock(Producto producto, int cantidad);

    void reponerStock(Producto producto, int cantidad);

    List<Producto> productosConStockCritico();

    List<Producto> productosBajoElUmbral(int umbral);
}
