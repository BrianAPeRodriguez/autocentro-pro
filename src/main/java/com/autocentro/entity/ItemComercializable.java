package com.autocentro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.util.UUID;

// Clase padre de Producto y ServicioTaller. Es abstracta porque no existe un "item" a secas,
// siempre es un producto o un servicio.
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class ItemComercializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String codigoReferencia;
    private String nombre;
    private String descripcion;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioBase;
    
    // detecta si dos ventas modificaron el mismo item a la vez (control optimista)
    @Version
    private long version;

    protected ItemComercializable() {
    }

    protected ItemComercializable(String codigoReferencia, String nombre, String descripcion, BigDecimal precioBase) {
        this.codigoReferencia = codigoReferencia;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioBase = Dinero.normalizar(precioBase);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigoReferencia() {
        return codigoReferencia;
    }

    public void setCodigoReferencia(String codigoReferencia) {
        this.codigoReferencia = codigoReferencia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = Dinero.normalizar(precioBase);
    }
}