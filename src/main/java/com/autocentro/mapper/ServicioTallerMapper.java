package com.autocentro.mapper;

import com.autocentro.dto.request.ServicioTallerRequest;
import com.autocentro.dto.response.ServicioTallerResponse;
import com.autocentro.entity.ServicioTaller;

import java.util.ArrayList;
import java.util.List;

public class ServicioTallerMapper {

    private ServicioTallerMapper() {
    }

    public static ServicioTaller aEntidad(ServicioTallerRequest request) {
        return new ServicioTaller(request.getCodigoReferencia(), request.getNombre(), request.getDescripcion(),
                request.getPrecioBase(), request.getDuracionMinutos(), request.isRequiereEquipoEspecial());
    }

    public static ServicioTallerResponse aResponse(ServicioTaller servicio) {
        ServicioTallerResponse response = new ServicioTallerResponse();
        response.setId(servicio.getId());
        response.setCodigoReferencia(servicio.getCodigoReferencia());
        response.setNombre(servicio.getNombre());
        response.setDescripcion(servicio.getDescripcion());
        response.setPrecioBase(servicio.getPrecioBase());
        response.setDuracionMinutos(servicio.getDuracionMinutos());
        response.setRequiereEquipoEspecial(servicio.isRequiereEquipoEspecial());
        return response;
    }

    public static List<ServicioTallerResponse> aResponse(List<ServicioTaller> servicios) {
        List<ServicioTallerResponse> lista = new ArrayList<>();
        for (ServicioTaller servicio : servicios) {
            lista.add(ServicioTallerMapper.aResponse(servicio));
        }
        return lista;
    }
}