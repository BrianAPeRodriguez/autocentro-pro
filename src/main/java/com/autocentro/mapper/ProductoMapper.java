package com.autocentro.mapper;

import com.autocentro.dto.request.ProductoRequest;
import com.autocentro.dto.response.ProductoResponse;
import com.autocentro.entity.Categoria;
import com.autocentro.entity.Marca;
import com.autocentro.entity.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductoMapper {

    private ProductoMapper() {
    }

    
    public static Producto aEntidad(ProductoRequest request, Marca marca, Categoria categoria) {
        return new Producto(request.getCodigoReferencia(), request.getNombre(), request.getDescripcion(),
                request.getPrecioBase(), marca, categoria, request.getStock(), request.getMesesGarantia());
    }

    public static ProductoResponse aResponse(Producto producto) {
        ProductoResponse response = new ProductoResponse();
        response.setId(producto.getId());
        response.setCodigoReferencia(producto.getCodigoReferencia());
        response.setNombre(producto.getNombre());
        response.setDescripcion(producto.getDescripcion());
        response.setPrecioBase(producto.getPrecioBase());
        if (producto.getMarca() != null) {
            response.setMarca(MarcaMapper.aResponse(producto.getMarca()));
        }
        if (producto.getCategoria() != null) {
            response.setCategoria(CategoriaMapper.aResponse(producto.getCategoria()));
        }
        response.setStock(producto.getStock());
        response.setMesesGarantia(producto.getMesesGarantia());
        return response;
    }

    public static List<ProductoResponse> aResponse(List<Producto> productos) {
        List<ProductoResponse> lista = new ArrayList<>();
        for (Producto producto : productos) {
            lista.add(aResponse(producto));
        }
        return lista;
    }
}