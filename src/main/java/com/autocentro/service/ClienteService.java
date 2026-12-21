package com.autocentro.service;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClienteService {

    ClienteResponse registrar(ClienteRequest request);

    ClienteResponse actualizar(UUID id, ClienteRequest request);

    void eliminar(UUID id);

    Optional<ClienteResponse> buscarPorId(UUID id);

    Optional<ClienteResponse> buscarPorDniCuit(String dniCuit);

    List<ClienteResponse> buscarPorNombreORazonSocial(String texto);

    List<ClienteResponse> listar();
}