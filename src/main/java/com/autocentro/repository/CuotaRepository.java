package com.autocentro.repository;

import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CuotaRepository extends JpaRepository<Cuota, UUID> {

    List<Cuota> findByVentaClienteIdAndEstadoOrderByFechaVencimientoAsc(UUID clienteId, EstadoCuota estado);

    List<Cuota> findByVentaClienteIdAndEstadoInOrderByFechaVencimientoAsc(UUID clienteId, List<EstadoCuota> estados);

    List<Cuota> findByVentaClienteIdAndEstadoAndFechaVencimientoBefore(
            UUID clienteId, EstadoCuota estado, LocalDate fecha);

    List<Cuota> findByVentaClienteIdAndEstadoInAndFechaVencimientoBefore(
            UUID clienteId, List<EstadoCuota> estados, LocalDate fecha);

    List<Cuota> findByVentaIdAndEstadoInOrderByNumeroCuotaAsc(UUID ventaId, List<EstadoCuota> estados);

    List<Cuota> findByEstadoAndFechaVencimientoBefore(EstadoCuota estado, LocalDate fecha);

    List<Cuota> findByEstadoAndFechaVencimientoBetween(EstadoCuota estado, LocalDate desde, LocalDate hasta);
}