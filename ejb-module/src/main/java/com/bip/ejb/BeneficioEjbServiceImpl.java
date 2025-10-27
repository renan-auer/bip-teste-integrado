package com.bip.ejb;

import com.bip.ejb.entity.Beneficio;
import com.bip.ejb.exception.BeneficioNotFoundException;
import com.bip.ejb.exception.SaldoInsuficienteException;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class BeneficioEjbServiceImpl implements BeneficioEjbService {

    private static final Logger log = LoggerFactory.getLogger(BeneficioEjbServiceImpl.class);

    @PersistenceContext(unitName = "BeneficioPU")
    private EntityManager em;

    @Override
    public Beneficio criar(Beneficio beneficio) {
        log.info("EJB: Criando benefício: {}", beneficio.getNome());
        beneficio.setDataCriacao(LocalDateTime.now());
        beneficio.setDataAtualizacao(LocalDateTime.now());
        if (beneficio.getSaldo() == null) {
            beneficio.setSaldo(BigDecimal.ZERO);
        }
        em.persist(beneficio);
        em.flush();
        log.info("EJB: Benefício criado com ID: {}", beneficio.getId());
        return beneficio;
    }

    @Override
    public Beneficio buscarPorId(Long id) {
        log.info("EJB: Buscando benefício ID: {}", id);
        Beneficio beneficio = em.find(Beneficio.class, id);
        if (beneficio == null) {
            throw new BeneficioNotFoundException("Benefício não encontrado com id: " + id);
        }
        return beneficio;
    }

    @Override
    public List<Beneficio> listarTodos() {
        log.info("EJB: Listando todos os benefícios");
        return em.createQuery("SELECT b FROM Beneficio b ORDER BY b.id", Beneficio.class)
                .getResultList();
    }

    @Override
    public Beneficio atualizar(Long id, Beneficio beneficioAtualizado) {
        log.info("EJB: Atualizando benefício ID: {}", id);
        Beneficio beneficio = buscarPorId(id);
        
        if (beneficioAtualizado.getNome() != null) {
            beneficio.setNome(beneficioAtualizado.getNome());
        }
        if (beneficioAtualizado.getDescricao() != null) {
            beneficio.setDescricao(beneficioAtualizado.getDescricao());
        }
        if (beneficioAtualizado.getSaldo() != null) {
            beneficio.setSaldo(beneficioAtualizado.getSaldo());
        }
        
        beneficio.setDataAtualizacao(LocalDateTime.now());
        Beneficio merged = em.merge(beneficio);
        em.flush();
        return merged;
    }

    @Override
    public void deletar(Long id) {
        log.info("EJB: Deletando benefício ID: {}", id);
        Beneficio beneficio = buscarPorId(id);
        em.remove(beneficio);
        em.flush();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transferir(Long origemId, Long destinoId, BigDecimal valor) {
        log.info("EJB: Iniciando transferência de R$ {} de {} para {}", 
            valor, origemId, destinoId);

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser maior que zero");
        }

        if (origemId.equals(destinoId)) {
            throw new IllegalArgumentException("Origem e destino não podem ser iguais");
        }

        try {
             Long primeiroId = origemId < destinoId ? origemId : destinoId;
            Long segundoId = origemId < destinoId ? destinoId : origemId;

            log.debug("EJB: Bloqueando recursos na ordem: {} -> {}", primeiroId, segundoId);

            Beneficio primeiro = em.find(Beneficio.class, primeiroId, LockModeType.PESSIMISTIC_WRITE);
            Beneficio segundo = em.find(Beneficio.class, segundoId, LockModeType.PESSIMISTIC_WRITE);

            if (primeiro == null) {
                throw new BeneficioNotFoundException("Benefício não encontrado com id: " + primeiroId);
            }
            if (segundo == null) {
                throw new BeneficioNotFoundException("Benefício não encontrado com id: " + segundoId);
            }

            Beneficio origem = origemId.equals(primeiroId) ? primeiro : segundo;
            Beneficio destino = origemId.equals(primeiroId) ? segundo : primeiro;

            log.debug("EJB: Saldo origem antes: R$ {}", origem.getSaldo());
            log.debug("EJB: Saldo destino antes: R$ {}", destino.getSaldo());

            if (origem.getSaldo().compareTo(valor) < 0) {
                throw new SaldoInsuficienteException(
                    String.format("Saldo insuficiente. Disponível: R$ %s, Solicitado: R$ %s", 
                        origem.getSaldo(), valor)
                );
            }

            origem.setSaldo(origem.getSaldo().subtract(valor));
            origem.setDataAtualizacao(LocalDateTime.now());

            destino.setSaldo(destino.getSaldo().add(valor));
            destino.setDataAtualizacao(LocalDateTime.now());

            em.merge(origem);
            em.merge(destino);
            em.flush();

            log.debug("EJB: Saldo origem após: R$ {}", origem.getSaldo());
            log.debug("EJB: Saldo destino após: R$ {}", destino.getSaldo());
            log.info("EJB: Transferência concluída com sucesso!");

        } catch (OptimisticLockException e) {
            log.error("EJB: Conflito de concorrência detectado", e);
            throw new RuntimeException("Conflito de concorrência detectado. Tente novamente.", e);
        } catch (SaldoInsuficienteException | BeneficioNotFoundException | IllegalArgumentException e) {
            log.error("EJB: Erro na transferência: {}", e.getMessage());
            throw e; 
        } catch (Exception e) {
            log.error("EJB: Erro inesperado na transferência", e);
            throw new RuntimeException("Erro ao processar transferência", e);
        }
    }

    @Override
    public BigDecimal consultarSaldo(Long id) {
        log.info("EJB: Consultando saldo do benefício ID: {}", id);
        Beneficio beneficio = buscarPorId(id);
        return beneficio.getSaldo();
    }
}
