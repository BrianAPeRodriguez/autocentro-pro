package com.autocentro.mapper;

import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.entity.Venta;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VentaMapper {

    private VentaMapper() {
    }

    public static VentaResponse aResponse(Venta venta, BigDecimal tasaMoraDiaria) {
        VentaResponse response = new VentaResponse();
        response.setId(venta.getId());
        response.setCodigoComprobante(venta.getCodigoComprobante());
        response.setFechaRegistro(venta.getFechaRegistro());
        if (venta.getCliente() != null) {
            response.setClienteId(venta.getCliente().getId());
            response.setClienteNombre(nombreCompleto(venta.getCliente()));
        }
        response.setTipoVenta(venta.getTipoVenta());
        response.setEstadoVenta(venta.getEstadoVenta());
        response.setSubtotal(venta.getSubtotal());
        response.setTotal(venta.getTotal());
        response.setDetalles(DetalleVentaMapper.aResponse(venta.getDetalles()));
        response.setCuotas(CuotaMapper.aResponse(venta.getCuotas(), tasaMoraDiaria));
        return response;
    }

    public static List<VentaResponse> aResponse(List<Venta> ventas, BigDecimal tasaMoraDiaria) {
        List<VentaResponse> lista = new ArrayList<>();
        for (Venta venta : ventas) {
            lista.add(aResponse(venta, tasaMoraDiaria));
        }
        return lista;
    }

    private static String nombreCompleto(Cliente cliente) {
        String nombre = cliente.getNombre() == null ? "" : cliente.getNombre();
        String apellido = cliente.getApellidoRazonSocial() == null ? "" : cliente.getApellidoRazonSocial();
        return (nombre + " " + apellido).trim();
    }
}