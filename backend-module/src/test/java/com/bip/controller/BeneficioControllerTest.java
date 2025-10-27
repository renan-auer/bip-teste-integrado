package com.bip.controller;

import com.bip.dto.BeneficioDTO;
import com.bip.dto.TransferenciaDTO;
import com.bip.service.BeneficioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BeneficioController.class)
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BeneficioService service;

    @Test
    void deveCriarBeneficio() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setNome("Vale Alimentação");
        dto.setDescricao("Benefício alimentação");
        dto.setSaldo(new BigDecimal("1000.00"));

        BeneficioDTO criado = new BeneficioDTO();
        criado.setId(1L);
        criado.setNome("Vale Alimentação");
        criado.setDescricao("Benefício alimentação");
        criado.setSaldo(new BigDecimal("1000.00"));
        criado.setDataCriacao(LocalDateTime.now());
        criado.setDataAtualizacao(LocalDateTime.now());

        when(service.criar(any(BeneficioDTO.class))).thenReturn(criado);

        mockMvc.perform(post("/beneficios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Vale Alimentação"));

        verify(service, times(1)).criar(any(BeneficioDTO.class));
    }

    @Test
    void deveBuscarPorId() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setId(1L);
        dto.setNome("Vale Transporte");
        dto.setSaldo(new BigDecimal("500.00"));

        when(service.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Vale Transporte"));

        verify(service, times(1)).buscarPorId(1L);
    }

    @Test
    void deveListarTodos() throws Exception {
        List<BeneficioDTO> lista = Arrays.asList(
                new BeneficioDTO(1L, "Vale Alimentação", "Desc 1", new BigDecimal("1000"), null, null),
                new BeneficioDTO(2L, "Vale Transporte", "Desc 2", new BigDecimal("500"), null, null)
        );

        when(service.listarTodos()).thenReturn(lista);

        mockMvc.perform(get("/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(service, times(1)).listarTodos();
    }

    @Test
    void deveAtualizarBeneficio() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setNome("Vale Alimentação Atualizado");
        dto.setSaldo(new BigDecimal("1500.00"));

        BeneficioDTO atualizado = new BeneficioDTO();
        atualizado.setId(1L);
        atualizado.setNome("Vale Alimentação Atualizado");
        atualizado.setSaldo(new BigDecimal("1500.00"));

        when(service.atualizar(eq(1L), any(BeneficioDTO.class))).thenReturn(atualizado);

        mockMvc.perform(put("/beneficios/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Vale Alimentação Atualizado"));

        verify(service, times(1)).atualizar(eq(1L), any(BeneficioDTO.class));
    }
}
