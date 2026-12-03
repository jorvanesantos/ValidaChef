package com.validachef.repository;

import com.validachef.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    @Query("SELECT m FROM MovimentacaoEstoque m " +
           "JOIN FETCH m.lote l " +
           "JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId " +
           "ORDER BY m.dataHora DESC")
    List<MovimentacaoEstoque> findHistoricoCompletoPorRestaurante(@Param("restauranteId") Long restauranteId);
}
