package com.bip.ejb;

import com.bip.ejb.entity.Beneficio;

import jakarta.ejb.Remote;
import java.math.BigDecimal;
import java.util.List;

@Remote
public interface BeneficioEjbService {
    Beneficio criar(Beneficio beneficio);
    Beneficio buscarPorId(Long id);
    List<Beneficio> listarTodos();
    Beneficio atualizar(Long id, Beneficio beneficioAtualizado);
    void deletar(Long id);
    void transferir(Long origemId, Long destinoId, BigDecimal valor);
    BigDecimal consultarSaldo(Long id);
}
