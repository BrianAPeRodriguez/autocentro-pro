package com.autocentro.repository;

import com.autocentro.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    Optional<Cliente> findByDniCuit(String dniCuit);
    List<Cliente> findByNombreContainingIgnoreCaseOrApellidoRazonSocialContainingIgnoreCase(
            String nombre, String apellidoRazonSocial);
}