package com.farmacia.recebimento.repository;

import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import com.farmacia.recebimento.model.Mercadoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MercadoriaRepository extends JpaRepository<Mercadoria, Long> {

    List<Mercadoria> findByStatus(StatusRecebimento status);

    List<Mercadoria> findByTipoProduto(TipoProduto tipoProduto);

    List<Mercadoria> findByNumeroNotaFiscal(String numeroNotaFiscal);
}
