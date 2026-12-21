package com.autocentro.mapper;

import com.autocentro.dto.request.CategoriaRequest;
import com.autocentro.dto.response.CategoriaResponse;
import com.autocentro.entity.Categoria;

import java.util.ArrayList;
import java.util.List;

public class CategoriaMapper {

    private CategoriaMapper() {
    }

    public static Categoria aEntidad(CategoriaRequest request) {
        return new Categoria(request.getNombre());
    }

    public static CategoriaResponse aResponse(Categoria categoria) {
        CategoriaResponse response = new CategoriaResponse();
        response.setId(categoria.getId());
        response.setNombre(categoria.getNombre());
        return response;
    }

    public static List<CategoriaResponse> aResponse(List<Categoria> categorias) {
        List<CategoriaResponse> lista = new ArrayList<>();
        for (Categoria categoria : categorias) {
            lista.add(aResponse(categoria));
        }
        return lista;
    }
}