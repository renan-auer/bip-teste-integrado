package com.bip.service;

import com.bip.dto.BeneficioDTO;
import com.bip.dto.TransferenciaDTO;
import com.bip.ejb.BeneficioEjbService;
import com.bip.ejb.entity.Beneficio;
import com.bip.ejb.exception.BeneficioNotFoundException;
import com.bip.ejb.exception.SaldoInsuficienteException;
import com.bip.mapper.BeneficioMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioEjbService ejbService;

    @Mock
    private BeneficioMapper mapper;

    @InjectMocks
    private BeneficioService service;

    private Beneficio beneficio;
    private BeneficioDTO beneficioDTO;

    @BeforeEach
    void setUp() {
        beneficio = new Beneficio();
        beneficio.setId(1L);
        beneficio.setNome("Vale Alimentação");
        beneficio.setSaldo(new BigDecimal("1000.00"));

        beneficioDTO = new BeneficioDTO();
        beneficioDTO.setId(1L);
        beneficioDTO.setNome("Vale Alimentação");
        beneficioDTO.setSaldo(new BigDecimal("1000.00"));
    }

    @Test
    void deveCriarBeneficio() {
        when(mapper.toEntity(any(BeneficioDTO.class))).thenReturn(beneficio);
        when(ejbService.criar(any(Beneficio.class))).thenReturn(beneficio);
        when(mapper.toDTO(any(Beneficio.class))).thenReturn(beneficioDTO);

        BeneficioDTO resultado = service.criar(beneficioDTO);

        assertNotNull(resultado);
        assertEquals("Vale Alimentação", resultado.getNome());
        verify(ejbService, times(1)).criar(any(Beneficio.class));
    }

    @Test
    void deveBuscarPorId() {
        when(ejbService.buscarPorId(1L)).thenReturn(beneficio);
        when(mapper.toDTO(any(Beneficio.class))).thenReturn(beneficioDTO);

        BeneficioDTO resultado = service.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(ejbService, times(1)).buscarPorId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoBeneficioNaoEncontrado() {
        when(ejbService.buscarPorId(999L)).thenThrow(new BeneficioNotFoundException("Não encontrado"));

        assertThrows(BeneficioNotFoundException.class, () -> service.buscarPorId(999L));
    }
}
