package com.autocentro.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String codigoComprobante;

    private LocalDateTime fechaRegistro;

    @ManyToOne
    private Cliente cliente;

    @Enumerated(EnumType.STRING)
    private TipoVenta tipoVenta;

    @Enumerated(EnumType.STRING)
    private EstadoVenta estadoVenta;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL)
    private List<DetalleVenta> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL)
    private List<Cuota> cuotas = new ArrayList<>();

    public Venta() {
        this.estadoVenta = EstadoVenta.ABIERTA;
    }

    public Venta(String codigoComprobante, LocalDateTime fechaRegistro, Cliente cliente,
                 TipoVenta tipoVenta, BigDecimal subtotal, BigDecimal total) {
        this.codigoComprobante = codigoComprobante;
        this.fechaRegistro = fechaRegistro;
        this.cliente = cliente;
        this.tipoVenta = tipoVenta;
        this.subtotal = Dinero.normalizar(subtotal);
        this.total = Dinero.normalizar(total);
        this.estadoVenta = EstadoVenta.ABIERTA;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigoComprobante() {
        return codigoComprobante;
    }

    public void setCodigoComprobante(String codigoComprobante) {
        this.codigoComprobante = codigoComprobante;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public TipoVenta getTipoVenta() {
        return tipoVenta;
    }

    public void setTipoVenta(TipoVenta tipoVenta) {
        this.tipoVenta = tipoVenta;
    }

    public EstadoVenta getEstadoVenta() {
        return estadoVenta;
    }

    public void setEstadoVenta(EstadoVenta estadoVenta) {
        this.estadoVenta = estadoVenta;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = Dinero.normalizar(subtotal);
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = Dinero.normalizar(total);
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
    }

    public List<Cuota> getCuotas() {
        return cuotas;
    }

    public void setCuotas(List<Cuota> cuotas) {
        this.cuotas = cuotas;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalle.setVenta(this);
        this.detalles.add(detalle);
    }

    public void agregarCuota(Cuota cuota) {
        cuota.setVenta(this);
        this.cuotas.add(cuota);
    }

    public void verificarCierre() {
        if (cuotas == null || cuotas.isEmpty()) {
            this.estadoVenta = EstadoVenta.CERRADA;
            return;
        }
        java.util.List<Cuota> activas = cuotas.stream()
                .filter(c -> c.getEstado() != EstadoCuota.ANULADA)
                .toList();
        if (activas.isEmpty()) {
            this.estadoVenta = EstadoVenta.CERRADA;
            return;
        }
        boolean todasPagadas = activas.stream().allMatch(c -> c.getEstado() == EstadoCuota.PAGADA);
        if (todasPagadas) {
            this.estadoVenta = EstadoVenta.CERRADA;
        } else {
            this.estadoVenta = EstadoVenta.ABIERTA;
        }
    }
}
