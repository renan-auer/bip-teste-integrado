package com.bip.service;

import com.bip.dto.BeneficioDTO;
import com.bip.dto.TransferenciaDTO;
import com.bip.ejb.BeneficioEjbService;
import com.bip.ejb.entity.Beneficio;
import com.bip.mapper.BeneficioMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BeneficioService {

    // Injeção do EJB remoto configurado no EjbConfig
    private final BeneficioEjbService ejbService;
    private final BeneficioMapper mapper;

    public BeneficioDTO criar(BeneficioDTO dto) {
        log.info("Criando novo benefício via EJB: {}", dto.getNome());
        Beneficio entity = mapper.toEntity(dto);
        Beneficio criado = ejbService.criar(entity);
        log.info("Benefício criado com ID: {}", criado.getId());
        return mapper.toDTO(criado);
    }

    public BeneficioDTO buscarPorId(Long id) {
        log.info("Buscando benefício via EJB - ID: {}", id);
        Beneficio entity = ejbService.buscarPorId(id);
        return mapper.toDTO(entity);
    }

    public List<BeneficioDTO> listarTodos() {
        log.info("Listando todos os benefícios via EJB");
        List<Beneficio> lista = ejbService.listarTodos();
        log.info("Encontrados {} benefícios", lista.size());
        return lista.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    public BeneficioDTO atualizar(Long id, BeneficioDTO dto) {
        log.info("Atualizando benefício via EJB - ID: {}", id);
        Beneficio entity = mapper.toEntity(dto);
        Beneficio atualizado = ejbService.atualizar(id, entity);
        log.info("Benefício atualizado: {}", atualizado.getNome());
        return mapper.toDTO(atualizado);
    }

    public void deletar(Long id) {
        log.info("Deletando benefício via EJB - ID: {}", id);
        ejbService.deletar(id);
        log.info("Benefício deletado com sucesso");
    }

    public void transferir(TransferenciaDTO dto) {
        log.info("Transferindo via EJB: R$ {} de {} para {}", 
            dto.getValor(), dto.getOrigemId(), dto.getDestinoId());
        
        ejbService.transferir(dto.getOrigemId(), dto.getDestinoId(), dto.getValor());
        
        log.info("Transferência concluída com sucesso");
    }

    public BigDecimal consultarSaldo(Long id) {
        log.info("Consultando saldo via EJB - ID: {}", id);
        BigDecimal saldo = ejbService.consultarSaldo(id);
        log.info("Saldo: R$ {}", saldo);
        return saldo;
    }
}
