package com.validachef.repository;

import com.validachef.entity.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId AND l.ativo = true AND l.quantidadeAtual > 0 " +
           "ORDER BY l.dataValidade ASC, l.dataEntrada ASC")
    List<Lote> findLotesDisponiveisOrdenadosPorValidade(@Param("restauranteId") Long restauranteId);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId AND l.insumo.id = :insumoId AND l.ativo = true AND l.quantidadeAtual > 0 " +
           "ORDER BY l.dataValidade ASC, l.dataEntrada ASC")
    List<Lote> findLotesDisponiveisPorInsumoFefo(@Param("restauranteId") Long restauranteId,
                                                  @Param("insumoId") Long insumoId);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId AND l.ativo = true AND l.quantidadeAtual > 0 AND l.dataValidade <= :dataLimite " +
           "ORDER BY l.dataValidade ASC")
    List<Lote> findLotesComValidadeAte(@Param("restauranteId") Long restauranteId,
                                       @Param("dataLimite") LocalDate dataLimite);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE l.id = :id AND i.restaurante.id = :restauranteId")
    Optional<Lote> findByIdAndRestauranteId(@Param("id") Long id, @Param("restauranteId") Long restauranteId);

    @Query("SELECT SUM(l.quantidadeAtual) FROM Lote l " +
           "WHERE l.insumo.id = :insumoId AND l.insumo.restaurante.id = :restauranteId AND l.ativo = true")
    BigDecimal somarEstoqueAtualPorInsumo(@Param("insumoId") Long insumoId,
                                          @Param("restauranteId") Long restauranteId);

    boolean existsByCodigoLoteIgnoreCaseAndInsumoId(String codigoLote, Long insumoId);
}
