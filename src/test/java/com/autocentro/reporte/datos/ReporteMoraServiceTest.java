package com.autocentro.reporte.datos;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.Dinero;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.repository.VentaRepository;
import com.autocentro.service.DatosDePrueba;
import com.autocentro.service.ParametroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ReporteMoraServiceTest {

    @Autowired
    private ReporteMoraService reporteMoraService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ParametroService parametroService;

    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30999222", "Luis", "Perez", null, null, null);
    }

    private Venta ventaConCuotas(String codigo, Cuota... cuotas) {
        Venta venta = new Venta(codigo, LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("300"), new BigDecimal("300"));
        for (Cuota cuota : cuotas) {
            venta.agregarCuota(cuota);
        }
        return ventaRepository.save(venta);
    }

    private List<FilaMora> filasDe(String comprobante) {
        return reporteMoraService.generar().filas().stream()
                .filter(f -> comprobante.equals(f.comprobante()))
                .toList();
    }

    @Test
    void incluyeCuotaVencidaConDiasDeMoraYMoraCalculada() {
        Cuota vencida = new Cuota(null, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(10), EstadoCuota.ADEUDADA);
        ventaConCuotas("RM-VENCIDA", vencida);

        List<FilaMora> filas = filasDe("RM-VENCIDA");

        assertEquals(1, filas.size());
        FilaMora fila = filas.get(0);
        BigDecimal tasa = parametroService.getDecimal(
                ParametroService.TASA_MORA_DIARIA, new BigDecimal("0.15"));

        assertEquals(10L, fila.diasMora());
        assertEquals(Dinero.de("100"), fila.importe());
        assertEquals(vencida.calcularMora(tasa), fila.mora());
        assertEquals(vencida.importeConMora(tasa), fila.importeConMora());
        assertEquals("Luis Perez", fila.cliente());
    }

    @Test
    void noIncluyeCuotasPagadasNiAunNoVencidas() {
        Cuota pagada = new Cuota(null, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(5), EstadoCuota.PAGADA);
        Cuota futura = new Cuota(null, 2, new BigDecimal("100"),
                LocalDate.now().plusDays(20), EstadoCuota.ADEUDADA);
        ventaConCuotas("RM-SINMORA", pagada, futura);

        assertTrue(filasDe("RM-SINMORA").isEmpty());
    }

    @Test
    void ordenaPorMayorAtrasoPrimero() {
        Cuota poca = new Cuota(null, 1, new BigDecimal("100"),
                LocalDate.now().minusDays(2), EstadoCuota.ADEUDADA);
        Cuota mucha = new Cuota(null, 2, new BigDecimal("100"),
                LocalDate.now().minusDays(30), EstadoCuota.VENCIDA);
        ventaConCuotas("RM-ORDEN", poca, mucha);

        List<FilaMora> filas = filasDe("RM-ORDEN");

        assertEquals(2, filas.size());
        assertEquals(30L, filas.get(0).diasMora());
        assertEquals(2L, filas.get(1).diasMora());
    }
}