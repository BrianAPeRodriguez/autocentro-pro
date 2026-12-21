package com.autocentro.service;

import com.autocentro.entity.Cliente;
import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.Venta;
import com.autocentro.repository.VentaRepository;
import com.autocentro.dto.response.CuotaResponse;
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

@SpringBootTest
@Transactional
class CobranzaServiceTest {

    @Autowired
    private CobranzaService cobranzaService;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DatosDePrueba datos;

    private Cliente cliente;

    @BeforeEach
    void cargarDatos() {
        cliente = datos.cliente("30111222", "Ana", "Gomez", null, null, null);
    }

    @Test
    void marcarCuotasVencidasPasaADEUDADAAVENCIDA() {
        Venta venta = new Venta("VTA-TEST-1", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().minusDays(1), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuota);
        cuota.setVenta(venta);
        ventaRepository.save(venta);

        int marcadas = cobranzaService.marcarCuotasVencidas();

        assertEquals(1, marcadas);
        assertEquals(EstadoCuota.VENCIDA, cuota.getEstado());
    }

    @Test
    void marcarCuotasVencidasNoTocaPagadas() {
        Venta venta = new Venta("VTA-TEST-2", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuota = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().minusDays(10), EstadoCuota.PAGADA);
        venta.getCuotas().add(cuota);
        cuota.setVenta(venta);
        ventaRepository.save(venta);

        int marcadas = cobranzaService.marcarCuotasVencidas();

        assertEquals(0, marcadas);
        assertEquals(EstadoCuota.PAGADA, cuota.getEstado());
    }

    @Test
    void cuotasProximasAVencerConParametroDefault() {
        Venta venta = new Venta("VTA-TEST-3", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("200"), new BigDecimal("200"));
        Cuota cuotaCercana = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().plusDays(2), EstadoCuota.ADEUDADA);
        Cuota cuotaLejana = new Cuota(venta, 2, new BigDecimal("100"), LocalDate.now().plusDays(10), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuotaCercana);
        venta.getCuotas().add(cuotaLejana);
        cuotaCercana.setVenta(venta);
        cuotaLejana.setVenta(venta);
        ventaRepository.save(venta);

        List<CuotaResponse> proximas = cobranzaService.cuotasProximasAVencer();

        assertEquals(1, proximas.size());
        assertEquals(cuotaCercana.getId(), proximas.get(0).getId());
    }

    @Test
    void cuotasProximasAVencerRespetaRangoEntreHoyYHasta() {
        Venta venta = new Venta("VTA-TEST-4", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("300"), new BigDecimal("300"));
        Cuota cuotaHoy = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now(), EstadoCuota.ADEUDADA);
        Cuota cuotaDentro = new Cuota(venta, 2, new BigDecimal("100"), LocalDate.now().plusDays(5), EstadoCuota.ADEUDADA);
        Cuota cuotaFuera = new Cuota(venta, 3, new BigDecimal("100"), LocalDate.now().plusDays(10), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuotaHoy);
        venta.getCuotas().add(cuotaDentro);
        venta.getCuotas().add(cuotaFuera);
        cuotaHoy.setVenta(venta);
        cuotaDentro.setVenta(venta);
        cuotaFuera.setVenta(venta);
        ventaRepository.save(venta);

        List<CuotaResponse> proximas = cobranzaService.cuotasProximasAVencer(5);

        assertEquals(2, proximas.size());
    }

    @Test
    void cuotasProximasAVencerIgnoraVencidasYPagadas() {
        Venta venta = new Venta("VTA-TEST-5", LocalDateTime.now(), cliente, TipoVenta.AHORA_12,
                new BigDecimal("300"), new BigDecimal("300"));
        Cuota cuotaVencida = new Cuota(venta, 1, new BigDecimal("100"), LocalDate.now().minusDays(1), EstadoCuota.VENCIDA);
        Cuota cuotaPagada = new Cuota(venta, 2, new BigDecimal("100"), LocalDate.now().plusDays(2), EstadoCuota.PAGADA);
        Cuota cuotaAdeudada = new Cuota(venta, 3, new BigDecimal("100"), LocalDate.now().plusDays(1), EstadoCuota.ADEUDADA);
        venta.getCuotas().add(cuotaVencida);
        venta.getCuotas().add(cuotaPagada);
        venta.getCuotas().add(cuotaAdeudada);
        cuotaVencida.setVenta(venta);
        cuotaPagada.setVenta(venta);
        cuotaAdeudada.setVenta(venta);
        ventaRepository.save(venta);

        List<CuotaResponse> proximas = cobranzaService.cuotasProximasAVencer(3);

        assertEquals(1, proximas.size());
        assertEquals(cuotaAdeudada.getId(), proximas.get(0).getId());
    }
}
