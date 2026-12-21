package com.autocentro.repository;

import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface VentaRepository extends JpaRepository<Venta, UUID> {

    List<Venta> findByClienteIdOrderByFechaRegistroDesc(UUID clienteId);

    List<Venta> findByFechaRegistroBetween(LocalDateTime desde, LocalDateTime hasta);

    List<Venta> findByTipoVenta(TipoVenta tipoVenta);
}