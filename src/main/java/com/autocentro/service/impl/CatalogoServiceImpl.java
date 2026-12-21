package com.autocentro.service.impl;

import com.autocentro.dto.request.CategoriaRequest;
import com.autocentro.dto.request.MarcaRequest;
import com.autocentro.dto.request.ProductoRequest;
import com.autocentro.dto.request.ServicioTallerRequest;
import com.autocentro.dto.response.CategoriaResponse;
import com.autocentro.dto.response.MarcaResponse;
import com.autocentro.dto.response.ProductoResponse;
import com.autocentro.dto.response.ServicioTallerResponse;
import com.autocentro.entity.Categoria;
import com.autocentro.entity.Marca;
import com.autocentro.entity.Producto;
import com.autocentro.entity.ServicioTaller;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.mapper.CategoriaMapper;
import com.autocentro.mapper.MarcaMapper;
import com.autocentro.mapper.ProductoMapper;
import com.autocentro.mapper.ServicioTallerMapper;
import com.autocentro.repository.CategoriaRepository;
import com.autocentro.repository.MarcaRepository;
import com.autocentro.repository.ProductoRepository;
import com.autocentro.repository.ServicioTallerRepository;
import com.autocentro.service.CatalogoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CatalogoServiceImpl implements CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ProductoRepository productoRepository;
    private final ServicioTallerRepository servicioTallerRepository;

    public CatalogoServiceImpl(CategoriaRepository categoriaRepository, MarcaRepository marcaRepository,
                               ProductoRepository productoRepository,
                               ServicioTallerRepository servicioTallerRepository) {
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.productoRepository = productoRepository;
        this.servicioTallerRepository = servicioTallerRepository;
    }

    @Override
    public CategoriaResponse guardarCategoria(CategoriaRequest request) {
        validarNombre(request.getNombre());
        Optional<Categoria> existente = categoriaRepository.findByNombreIgnoreCase(request.getNombre());
        if (existente.isPresent()) {
            return CategoriaMapper.aResponse(existente.get());
        }
        return CategoriaMapper.aResponse(categoriaRepository.save(CategoriaMapper.aEntidad(request)));
    }

    @Override
    public MarcaResponse guardarMarca(MarcaRequest request) {
        validarNombre(request.getNombre());
        Optional<Marca> existente = marcaRepository.findByNombreIgnoreCase(request.getNombre());
        if (existente.isPresent()) {
            return MarcaMapper.aResponse(existente.get());
        }
        return MarcaMapper.aResponse(marcaRepository.save(MarcaMapper.aEntidad(request)));
    }

    @Override
    public ProductoResponse guardarProducto(ProductoRequest request) {
        validarPrecio(request.getPrecioBase());
        if (request.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        Marca marca = null;
        if (request.getMarcaId() != null) {
            marca = marcaRepository.findById(request.getMarcaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Marca", request.getMarcaId()));
        }
        Categoria categoria = null;
        if (request.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoria", request.getCategoriaId()));
        }
        Producto guardado = productoRepository.save(ProductoMapper.aEntidad(request, marca, categoria));
        return ProductoMapper.aResponse(guardado);
    }

    @Override
    public ServicioTallerResponse guardarServicio(ServicioTallerRequest request) {
        validarPrecio(request.getPrecioBase());
        ServicioTaller guardado = servicioTallerRepository.save(ServicioTallerMapper.aEntidad(request));
        return ServicioTallerMapper.aResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> productosPorCategoria(UUID categoriaId) {
        return ProductoMapper.aResponse(productoRepository.findByCategoriaId(categoriaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> productosPorMarca(UUID marcaId) {
        return ProductoMapper.aResponse(productoRepository.findByMarcaId(marcaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> productosPorRangoDePrecio(BigDecimal minimo, BigDecimal maximo) {
        if (minimo == null || maximo == null) {
            throw new IllegalArgumentException("Los precios deben ser informados");
        }
        if (minimo.compareTo(maximo) > 0) {
            throw new IllegalArgumentException("El precio minimo no puede ser mayor al maximo");
        }
        return ProductoMapper.aResponse(productoRepository.findByPrecioBaseBetween(minimo, maximo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioTallerResponse> serviciosPorNombre(String nombre) {
        return ServicioTallerMapper.aResponse(servicioTallerRepository.findByNombreContainingIgnoreCase(nombre));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioTallerResponse> serviciosPorDuracion(int minimo, int maximo) {
        return ServicioTallerMapper.aResponse(servicioTallerRepository.findByDuracionMinutosBetween(minimo, maximo));
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
    }

    private void validarPrecio(BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio tiene que ser mayor a 0");
        }
    }
}
