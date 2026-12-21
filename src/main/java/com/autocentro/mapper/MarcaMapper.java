package com.autocentro.mapper;

import com.autocentro.dto.request.MarcaRequest;
import com.autocentro.dto.response.MarcaResponse;
import com.autocentro.entity.Marca;

import java.util.ArrayList;
import java.util.List;

public class MarcaMapper {

    private MarcaMapper() {
    }

    public static Marca aEntidad(MarcaRequest request) {
        return new Marca(request.getNombre());
    }

    public static MarcaResponse aResponse(Marca marca) {
        MarcaResponse response = new MarcaResponse();
        response.setId(marca.getId());
        response.setNombre(marca.getNombre());
        return response;
    }

    public static List<MarcaResponse> aResponse(List<Marca> marcas) {
        List<MarcaResponse> lista = new ArrayList<>();
        for (Marca marca : marcas) {
            lista.add(aResponse(marca));
        }
        return lista;
    }
}