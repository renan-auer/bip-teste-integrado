package com.bip.mapper;

import com.bip.dto.BeneficioDTO;
import com.bip.ejb.entity.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioMapper {

    public BeneficioDTO toDTO(Beneficio entity) {
        if (entity == null) {
            return null;
        }

        BeneficioDTO dto = new BeneficioDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setDescricao(entity.getDescricao());
        dto.setSaldo(entity.getSaldo());
        dto.setDataCriacao(entity.getDataCriacao());
        dto.setDataAtualizacao(entity.getDataAtualizacao());
        return dto;
    }

    public Beneficio toEntity(BeneficioDTO dto) {
        if (dto == null) {
            return null;
        }

        Beneficio entity = new Beneficio();
        entity.setId(dto.getId());
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());
        entity.setSaldo(dto.getSaldo());
        return entity;
    }
}
