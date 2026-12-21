package com.autocentro.controller;

import com.autocentro.dto.request.ClienteRequest;
import com.autocentro.dto.response.ClienteResponse;
import com.autocentro.dto.response.EstadoCuentaResponse;
import com.autocentro.exception.ClienteNoEncontradoException;
import com.autocentro.service.ClienteService;
import com.autocentro.service.EstadoCuentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Clientes", description = "Alta, modificacion, consulta y estado de cuenta de los clientes")
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final EstadoCuentaService estadoCuentaService;

    public ClienteController(ClienteService clienteService, EstadoCuentaService estadoCuentaService) {
        this.clienteService = clienteService;
        this.estadoCuentaService = estadoCuentaService;
    }

    @Operation(summary = "Registra un cliente",
            description = "El DNI o CUIT debe ser unico. Los clientes quedan habilitados por defecto.")
    @PostMapping
    public ResponseEntity<ClienteResponse> registrar(@RequestBody ClienteRequest request) {
        ClienteResponse creado = clienteService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualiza los datos de un cliente",
            description = "Permite modificar telefono, email, direccion y demas datos de contacto.")
    @PutMapping("/{id}")
    public ClienteResponse actualizar(
            @Parameter(description = "Identificador del cliente", required = true)
            @PathVariable UUID id,
            @RequestBody ClienteRequest request) {
        return clienteService.actualizar(id, request);
    }

    @Operation(summary = "Busca un cliente por su identificador")
    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(
            @Parameter(description = "Identificador del cliente", required = true)
            @PathVariable UUID id) {
        return clienteService.buscarPorId(id)
                .orElseThrow(() -> new ClienteNoEncontradoException("No existe un cliente con id " + id));
    }

    @Operation(summary = "Lista los clientes",
            description = "Sin filtros devuelve todos los clientes; con texto busca por nombre o razon social.")
    @GetMapping
    public List<ClienteResponse> listar(
            @Parameter(description = "Texto a buscar en nombre o razon social", example = "Gomez")
            @RequestParam(required = false) String texto) {
        if (texto != null && !texto.isBlank()) {
            return clienteService.buscarPorNombreORazonSocial(texto);
        }
        return clienteService.listar();
    }

    @Operation(summary = "Elimina un cliente por su identificador")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador del cliente", required = true)
            @PathVariable UUID id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Consulta el estado de cuenta de un cliente",
            description = "Devuelve las ventas, las cuotas y los saldos del cliente.")
    @GetMapping("/{id}/estado-cuenta")
    public EstadoCuentaResponse estadoDeCuenta(
            @Parameter(description = "Identificador del cliente", required = true)
            @PathVariable UUID id) {
        clienteService.buscarPorId(id)
                .orElseThrow(() -> new ClienteNoEncontradoException("No existe un cliente con id " + id));
        return estadoCuentaService.estadoDeCuenta(id);
    }
}
