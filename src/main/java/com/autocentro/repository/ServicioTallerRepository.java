package com.autocentro.repository;

import com.autocentro.entity.ServicioTaller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServicioTallerRepository extends JpaRepository<ServicioTaller, UUID> {

    List<ServicioTaller> findByNombreContainingIgnoreCase(String nombre);

    List<ServicioTaller> findByDuracionMinutos(int duracionMinutos);

    List<ServicioTaller> findByDuracionMinutosBetween(int minimo, int maximo);
}