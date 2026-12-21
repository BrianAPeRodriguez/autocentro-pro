package com.autocentro.repository;

import com.autocentro.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, UUID> {

    @Query("""
            select d.item.id as itemId, d.item.nombre as nombre,
                   sum(d.cantidad) as unidades, sum(d.subtotal) as recaudacion
            from DetalleVenta d
            where d.venta.fechaRegistro >= :desde and d.venta.fechaRegistro < :hasta
            group by d.item.id, d.item.nombre
            order by sum(d.cantidad) desc, d.item.nombre asc
            """)
    List<ResumenRotacion> resumirRotacion(@Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta);

    interface ResumenRotacion {

        UUID getItemId();

        String getNombre();

        Long getUnidades();

        BigDecimal getRecaudacion();
    }
}
