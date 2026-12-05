package com.validachef.repository;

import com.validachef.entity.Movimentacao;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    @Query("SELECT m FROM Movimentacao m " +
           "JOIN FETCH m.lote l " +
           "JOIN FETCH l.insumo i " +
           "LEFT JOIN FETCH m.usuario u " +
           "WHERE m.restaurante.id = :restauranteId " +
           "ORDER BY m.dataMovimentacao DESC, m.id DESC")
    List<Movimentacao> findHistoricoCompletoPorRestaurante(@Param("restauranteId") Long restauranteId);

    @Query("SELECT m FROM Movimentacao m " +
           "JOIN FETCH m.lote l " +
           "JOIN FETCH l.insumo i " +
           "LEFT JOIN FETCH m.usuario u " +
           "WHERE m.restaurante.id = :restauranteId " +
           "ORDER BY m.dataMovimentacao DESC, m.id DESC")
    List<Movimentacao> findRecentesPorRestaurante(@Param("restauranteId") Long restauranteId,
                                                  Pageable pageable);
}
