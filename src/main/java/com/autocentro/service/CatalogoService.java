package com.autocentro.service;

import com.autocentro.dto.request.CategoriaRequest;
import com.autocentro.dto.request.MarcaRequest;
import com.autocentro.dto.request.ProductoRequest;
import com.autocentro.dto.request.ServicioTallerRequest;
import com.autocentro.dto.response.CategoriaResponse;
import com.autocentro.dto.response.MarcaResponse;
import com.autocentro.dto.response.ProductoResponse;
import com.autocentro.dto.response.ServicioTallerResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CatalogoService {

    CategoriaResponse guardarCategoria(CategoriaRequest request);

    MarcaResponse guardarMarca(MarcaRequest request);

    ProductoResponse guardarProducto(ProductoRequest request);

    ServicioTallerResponse guardarServicio(ServicioTallerRequest request);

    List<ProductoResponse> productosPorCategoria(UUID categoriaId);

    List<ProductoResponse> productosPorMarca(UUID marcaId);

    List<ProductoResponse> productosPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo);

    List<ServicioTallerResponse> serviciosPorNombre(String nombre);

    List<ServicioTallerResponse> serviciosPorDuracion(int minimo, int maximo);
}
