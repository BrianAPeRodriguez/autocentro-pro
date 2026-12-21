package com.autocentro.repository;

import com.autocentro.entity.Marca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MarcaRepository extends JpaRepository<Marca, UUID> {

    Optional<Marca> findByNombreIgnoreCase(String nombre);
}