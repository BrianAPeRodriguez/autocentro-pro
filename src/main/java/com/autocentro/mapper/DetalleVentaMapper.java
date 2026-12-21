package com.autocentro.mapper;

import com.autocentro.dto.response.DetalleVentaResponse;
import com.autocentro.entity.DetalleVenta;

import java.util.ArrayList;
import java.util.List;

public class DetalleVentaMapper {

    private DetalleVentaMapper() {
    }

    public static DetalleVentaResponse aResponse(DetalleVenta detalle) {
        DetalleVentaResponse response = new DetalleVentaResponse();
        if (detalle.getItem() != null) {
            response.setItemId(detalle.getItem().getId());
            response.setNombreItem(detalle.getItem().getNombre());
        }
        response.setCantidad(detalle.getCantidad());
        response.setPrecioUnitario(detalle.getPrecioUnitario());
        response.setSubtotal(detalle.getSubtotal());
        return response;
    }

    public static List<DetalleVentaResponse> aResponse(List<DetalleVenta> detalles) {
        List<DetalleVentaResponse> lista = new ArrayList<>();
        for (DetalleVenta detalle : detalles) {
            lista.add(aResponse(detalle));
        }
        return lista;
    }
}