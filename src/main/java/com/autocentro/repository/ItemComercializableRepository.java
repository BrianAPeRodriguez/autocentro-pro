package com.autocentro.repository;

import com.autocentro.entity.ItemComercializable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

// Sirve para buscar un item sin saber si es producto o servicio
public interface ItemComercializableRepository extends JpaRepository<ItemComercializable, UUID> {
}