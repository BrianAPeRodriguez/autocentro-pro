package com.autocentro.mapper;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;
import com.autocentro.entity.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ClienteMapper {

    private ClienteMapper() {
    }

    public static Cliente aEntidad(ClienteRequest request) {
        Cliente cliente = new Cliente(request.getDniCuit(), request.getNombre(), request.getApellidoRazonSocial(),
                request.getTelefono(), request.getEmail(), request.getDireccion(), request.getTipoCliente());
        if (request.getHabilitado() != null) {
            cliente.setHabilitado(request.getHabilitado());
        }
        return cliente;
    }

    public static ClienteResponse aResponse(Cliente cliente) {
        ClienteResponse response = new ClienteResponse();
        response.setId(cliente.getId());
        response.setDniCuit(cliente.getDniCuit());
        response.setNombre(cliente.getNombre());
        response.setApellidoRazonSocial(cliente.getApellidoRazonSocial());
        response.setTelefono(cliente.getTelefono());
        response.setEmail(cliente.getEmail());
        response.setDireccion(cliente.getDireccion());
        response.setTipoCliente(cliente.getTipoCliente());
        response.setHabilitado(cliente.isHabilitado());
        return response;
    }

    public static List<ClienteResponse> aResponse(List<Cliente> clientes) {
        List<ClienteResponse> lista = new ArrayList<>();
        for (Cliente cliente : clientes) {
            lista.add(aResponse(cliente));
        }
        return lista;
    }
}