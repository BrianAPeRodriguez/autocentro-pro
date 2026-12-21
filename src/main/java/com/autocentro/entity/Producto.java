package com.autocentro.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

@Entity
public class Producto extends ItemComercializable {

    @ManyToOne
    private Marca marca;

    @ManyToOne
    private Categoria categoria;

    private int stock;
    private int mesesGarantia;

    public Producto() {
    }

    // El constructor refleja los 8 atributos de la entidad: un builder agregaria complejidad
    // sin ganancia real para este caso simple.
    @SuppressWarnings("java:S107")
    public Producto(String codigoReferencia, String nombre, String descripcion, BigDecimal precioBase,
                    Marca marca, Categoria categoria, int stock, int mesesGarantia) {
        super(codigoReferencia, nombre, descripcion, precioBase);
        this.marca = marca;
        this.categoria = categoria;
        this.stock = stock;
        this.mesesGarantia = mesesGarantia;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public void setMesesGarantia(int mesesGarantia) {
        this.mesesGarantia = mesesGarantia;
    }
}