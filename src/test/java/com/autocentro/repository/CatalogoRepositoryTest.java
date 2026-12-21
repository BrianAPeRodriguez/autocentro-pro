 package com.autocentro.repository;


import com.autocentro.entity.Categoria;

import com.autocentro.entity.Marca;

import com.autocentro.entity.Producto;

import com.autocentro.entity.ServicioTaller;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;


import java.math.BigDecimal;

import java.util.List;


import static org.junit.jupiter.api.Assertions.assertEquals;


@DataJpaTest

class CatalogoRepositoryTest {


@Autowired

private CategoriaRepository categoriaRepository;

@Autowired

private MarcaRepository marcaRepository;

@Autowired

private ProductoRepository productoRepository;

@Autowired

private ServicioTallerRepository servicioTallerRepository;


private Categoria baterias;

private Categoria aceites;

private Marca moura;

private Marca shell;


@BeforeEach

void cargarDatos() {

baterias = categoriaRepository.save(new Categoria("Baterias"));

aceites = categoriaRepository.save(new Categoria("Aceites"));

moura = marcaRepository.save(new Marca("Moura"));

shell = marcaRepository.save(new Marca("Shell"));

Marca willard = marcaRepository.save(new Marca("Willard"));


productoRepository.save(new Producto("BAT-60", "Bateria 60Ah", "", new BigDecimal("120000"), moura, baterias, 10, 12));

productoRepository.save(new Producto("BAT-75", "Bateria 75Ah", "", new BigDecimal("150000"), willard, baterias, 2, 18));

productoRepository.save(new Producto("ACE-5W30", "Aceite 5W30", "", new BigDecimal("45000"), shell, aceites, 30, 0));


servicioTallerRepository.save(new ServicioTaller("SRV-ALI", "Alineacion 3D", "", new BigDecimal("35000"), 60, true));

servicioTallerRepository.save(new ServicioTaller("SRV-BAL", "Balanceo computarizado", "", new BigDecimal("20000"), 30, false));

servicioTallerRepository.save(new ServicioTaller("SRV-DIAG", "Diagnostico integral", "", new BigDecimal("25000"), 90, true));

}


@Test

void filtraProductosPorCategoria() {

assertEquals(2, productoRepository.findByCategoriaId(baterias.getId()).size());

assertEquals(1, productoRepository.findByCategoriaId(aceites.getId()).size());

}


@Test

void filtraProductosPorMarca() {

List<Producto> productos = productoRepository.findByMarcaId(moura.getId());


assertEquals(1, productos.size());

assertEquals("BAT-60", productos.get(0).getCodigoReferencia());

}


@Test

void filtraProductosPorRangoDePrecio() {

List<Producto> productos = productoRepository.findByPrecioBaseBetween(
new BigDecimal("100000"), new BigDecimal("140000"));


assertEquals(1, productos.size());

assertEquals("BAT-60", productos.get(0).getCodigoReferencia());

}


@Test

void encuentraProductosConStockBajo() {

List<Producto> productos = productoRepository.findByStockLessThanEqual(5);


assertEquals(1, productos.size());

assertEquals("BAT-75", productos.get(0).getCodigoReferencia());

}


@Test

void buscaServiciosPorNombre() {

List<ServicioTaller> servicios = servicioTallerRepository.findByNombreContainingIgnoreCase("alineacion");


assertEquals(1, servicios.size());

assertEquals(60, servicios.get(0).getDuracionMinutos());

}


@Test

void buscaServiciosPorDuracion() {

assertEquals(1, servicioTallerRepository.findByDuracionMinutos(30).size());

assertEquals(2, servicioTallerRepository.findByDuracionMinutosBetween(60, 120).size());

}

} 