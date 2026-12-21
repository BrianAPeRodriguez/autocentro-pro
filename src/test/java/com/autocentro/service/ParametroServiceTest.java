package com.autocentro.service;

import com.autocentro.entity.ParametroSistema;
import com.autocentro.repository.ParametroSistemaRepository;
import com.autocentro.service.impl.ParametroServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParametroServiceTest {

    @Mock
    private ParametroSistemaRepository repository;

    @InjectMocks
    private ParametroServiceImpl parametroService;

    @Test
    void sinParametroDevuelveElValorPorDefecto() {
        when(repository.findById("no.existe")).thenReturn(Optional.empty());

        BigDecimal valor = parametroService.getDecimal("no.existe", new BigDecimal("7"));
        
        assertEquals(new BigDecimal("7"), valor);
    }

    @Test
    void sembrarCargaLosValoresIniciales() {
        // Simulamos que no existen previamente en la base de datos
        when(repository.existsById(anyString())).thenReturn(false);

        parametroService.sembrarValoresIniciales();

        // Verificamos que se intentaron guardar los parámetros iniciales
        verify(repository, times(4)).save(any(ParametroSistema.class));
    }

    @Test
    void sembrarDosVecesNoPisaUnValorModificado() {
        // Simulamos que ninguno de los parametros iniciales existe...
        when(repository.existsById(anyString())).thenReturn(false);
        // ...salvo el que ya fue modificado, que ya esta en la base
        when(repository.existsById(ParametroService.DIAS_ANTICIPACION)).thenReturn(true);

        parametroService.sembrarValoresIniciales();

        // Verificamos que al ya existir, no se vuelve a invocar el save para ese caso
        verify(repository, never()).save(argThat(p -> p.getClave().equals(ParametroService.DIAS_ANTICIPACION)));
    }
}