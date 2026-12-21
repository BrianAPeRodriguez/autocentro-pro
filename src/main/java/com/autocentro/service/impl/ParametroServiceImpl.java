package com.autocentro.service.impl;

import com.autocentro.entity.ParametroSistema;
import com.autocentro.repository.ParametroSistemaRepository;
import com.autocentro.service.ParametroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class ParametroServiceImpl implements ParametroService {

    private final ParametroSistemaRepository repository;

    public ParametroServiceImpl(ParametroSistemaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getDecimal(String clave, BigDecimal porDefecto) {
        Optional<ParametroSistema> p = repository.findById(clave);
        if (p.isEmpty()) {
            return porDefecto;
        }
        return new BigDecimal(p.get().getValor());
    }

    @Override
    @Transactional(readOnly = true)
    public int getEntero(String clave, int porDefecto) {
        Optional<ParametroSistema> p = repository.findById(clave);
        if (p.isEmpty()) {
            return porDefecto;
        }
        return Integer.parseInt(p.get().getValor());
    }

    @Override
    public void guardar(String clave, String valor, String descripcion) {
        repository.save(new ParametroSistema(clave, valor, descripcion));
    }

    @Override
    public void sembrarValoresIniciales() {
        crearSiNoExiste(TASA_MORA_DIARIA, "0.15", "Tasa de interes diaria por mora, en porcentaje");
        crearSiNoExiste(DIAS_ANTICIPACION, "3", "Dias de anticipacion para detectar cuotas por vencer");
        crearSiNoExiste(DESCUENTO_CONTADO, "10", "Descuento de venta de contado, en porcentaje");
        crearSiNoExiste(RECARGO_AHORA_12, "20", "Recargo del plan Ahora 12, en porcentaje");
    }

    private void crearSiNoExiste(String clave, String valor, String descripcion) {
        if (!repository.existsById(clave)) {
            repository.save(new ParametroSistema(clave, valor, descripcion));
        }
    }
}
