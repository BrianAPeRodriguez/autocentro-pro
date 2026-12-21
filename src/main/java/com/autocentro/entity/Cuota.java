package com.autocentro.entity;

import com.autocentro.entity.state.AdeudadaState;
import com.autocentro.entity.state.AnuladaState;
import com.autocentro.entity.state.EstadoCuotaState;
import com.autocentro.entity.state.PagadaState;
import com.autocentro.entity.state.VencidaState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "cuotas")
public class Cuota {

    private static final BigDecimal CIENTO = new BigDecimal("100");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    private Venta venta;

    private int numeroCuota;

    @Column(precision = 12, scale = 2)
    private BigDecimal importe;

    private LocalDate fechaVencimiento;

    @Enumerated(EnumType.STRING)
    private EstadoCuota estado;

    private LocalDate fechaPago;

    @Transient
    private EstadoCuotaState estadoState;

    public Cuota() {
    }

    public Cuota(Venta venta, int numeroCuota, BigDecimal importe,
                 LocalDate fechaVencimiento, EstadoCuota estado) {
        this.venta = venta;
        this.numeroCuota = numeroCuota;
        this.importe = Dinero.normalizar(importe);
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public int getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(int numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = Dinero.normalizar(importe);
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public EstadoCuota getEstado() {
        return estado;
    }

    public void setEstado(EstadoCuota estado) {
        this.estado = estado;
        this.estadoState = resolverEstado(estado);
    }

    public void setEstado(EstadoCuotaState estadoState) {
        this.estadoState = estadoState;
    }

    public EstadoCuota getEstadoEnum() {
        return estado;
    }

    public void setEstadoEnum(EstadoCuota estado) {
        this.estado = estado;
        this.estadoState = resolverEstado(estado);
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    @Transient
    public boolean estaVencida() {
        if (estado == EstadoCuota.PAGADA || estado == EstadoCuota.ANULADA) {
            return false;
        }
        return fechaVencimiento != null && fechaVencimiento.isBefore(ZonaHoraria.hoy());
    }

    @Transient
    public long diasMora() {
        if (!estaVencida()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaVencimiento, ZonaHoraria.hoy());
    }

    @Transient
    public BigDecimal importeConMora(BigDecimal tasaMoraDiaria) {
        if (tasaMoraDiaria == null || diasMora() <= 0) {
            return Dinero.normalizar(importe);
        }
        BigDecimal tasaDiaria = tasaMoraDiaria.divide(CIENTO, 10, RoundingMode.HALF_UP);
        BigDecimal factor = BigDecimal.ONE.add(tasaDiaria.multiply(BigDecimal.valueOf(diasMora())));
        return Dinero.normalizar(importe.multiply(factor));
    }

    @Transient
    public BigDecimal calcularMora(BigDecimal tasaMoraDiaria) {
        if (tasaMoraDiaria == null || diasMora() <= 0) {
            return Dinero.cero();
        }
        BigDecimal conMora = importeConMora(tasaMoraDiaria);
        return conMora.subtract(Dinero.normalizar(importe));
    }

    public void actualizarEstadoPorVencimiento() {
        if (estado == EstadoCuota.ADEUDADA && estaVencida()) {
            this.estado = EstadoCuota.VENCIDA;
        }
    }

    public void pagar() {
        if (this.estadoState == null) {
            this.estadoState = resolverEstado(this.estado);
        }
        this.estadoState.pagar(this);
    }

    public void anular() {
        if (this.estadoState == null) {
            this.estadoState = resolverEstado(this.estado);
        }
        this.estadoState.anular(this);
    }

    public boolean estaVencidaCuotaState() {
        if (this.estadoState == null) {
            this.estadoState = resolverEstado(this.estado);
        }
        return this.estadoState.estaVencida();
    }

    private EstadoCuotaState resolverEstado(EstadoCuota enumEstado) {
        if (enumEstado == null) return new AdeudadaState();
        switch (enumEstado) {
            case PAGADA: return new PagadaState();
            case VENCIDA: return new VencidaState();
            case ANULADA: return new AnuladaState();
            case ADEUDADA:
            default: return new AdeudadaState();
        }
    }
}
