package com.autocentro.service.impl;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;
import com.autocentro.entity.Cliente;
import com.autocentro.exception.ClienteNoEncontradoException;
import com.autocentro.exception.DniCuitDuplicadoException;
import com.autocentro.mapper.ClienteMapper;
import com.autocentro.repository.ClienteRepository;
import com.autocentro.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public ClienteResponse registrar(ClienteRequest request) {
        validarDatosObligatorios(request);
        validarDniCuitUnico(request.getDniCuit(), null);
        Cliente guardado = clienteRepository.save(ClienteMapper.aEntidad(request));
        return ClienteMapper.aResponse(guardado);
    }

    @Override
    public ClienteResponse actualizar(UUID id, ClienteRequest request) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException("No existe un cliente con id " + id));

        validarDatosObligatorios(request);
        validarDniCuitUnico(request.getDniCuit(), id);

        existente.setDniCuit(request.getDniCuit());
        existente.setNombre(request.getNombre());
        existente.setApellidoRazonSocial(request.getApellidoRazonSocial());
        existente.setTelefono(request.getTelefono());
        existente.setEmail(request.getEmail());
        existente.setDireccion(request.getDireccion());
        existente.setTipoCliente(request.getTipoCliente());
        if (request.getHabilitado() != null) {
            existente.setHabilitado(request.getHabilitado());
        }

        return ClienteMapper.aResponse(clienteRepository.save(existente));
    }

    @Override
    public void eliminar(UUID id) {
        if (!clienteRepository.existsById(id)) {
            throw new ClienteNoEncontradoException("No existe un cliente con id " + id);
        }
        clienteRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClienteResponse> buscarPorId(UUID id) {
        return clienteRepository.findById(id).map(ClienteMapper::aResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClienteResponse> buscarPorDniCuit(String dniCuit) {
        return clienteRepository.findByDniCuit(dniCuit).map(ClienteMapper::aResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarPorNombreORazonSocial(String texto) {
        return ClienteMapper.aResponse(clienteRepository
                .findByNombreContainingIgnoreCaseOrApellidoRazonSocialContainingIgnoreCase(texto, texto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return ClienteMapper.aResponse(clienteRepository.findAll());
    }

    private void validarDatosObligatorios(ClienteRequest request) {
        if (request.getDniCuit() == null || request.getDniCuit().isBlank()) {
            throw new IllegalArgumentException("El DNI/CUIT es obligatorio");
        }
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (request.getTipoCliente() == null) {
            throw new IllegalArgumentException("El tipo de cliente es obligatorio");
        }
    }

    private void validarDniCuitUnico(String dniCuit, UUID idActual) {
        clienteRepository.findByDniCuit(dniCuit)
                .filter(encontrado -> !encontrado.getId().equals(idActual))
                .ifPresent(encontrado -> {
                    throw new DniCuitDuplicadoException("Ya existe un cliente con DNI/CUIT " + dniCuit);
                });
    }
}