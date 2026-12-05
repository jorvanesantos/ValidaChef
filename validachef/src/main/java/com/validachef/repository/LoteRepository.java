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
           "WHERE i.restaurante.id = :restauranteId AND i.ativo = true AND l.quantidadeDisponivel > 0 " +
           "ORDER BY l.dataValidade ASC, l.dataEntrada ASC")
    List<Lote> findLotesDisponiveisOrdenadosPorValidade(@Param("restauranteId") Long restauranteId);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId AND l.insumo.id = :insumoId AND i.ativo = true AND l.quantidadeDisponivel > 0 " +
           "ORDER BY l.dataValidade ASC, l.dataEntrada ASC")
    List<Lote> findLotesDisponiveisPorInsumoOrdenadosPorValidade(@Param("restauranteId") Long restauranteId,
                                                                 @Param("insumoId") Long insumoId);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE i.restaurante.id = :restauranteId AND i.ativo = true AND l.quantidadeDisponivel > 0 AND l.dataValidade <= :dataLimite " +
           "ORDER BY l.dataValidade ASC")
    List<Lote> findLotesComValidadeAte(@Param("restauranteId") Long restauranteId,
                                       @Param("dataLimite") LocalDate dataLimite);

    @Query("SELECT l FROM Lote l JOIN FETCH l.insumo i " +
           "WHERE l.id = :id AND i.restaurante.id = :restauranteId")
    Optional<Lote> findByIdAndRestauranteId(@Param("id") Long id, @Param("restauranteId") Long restauranteId);

    @Query("SELECT COALESCE(SUM(l.quantidadeDisponivel), 0) FROM Lote l " +
           "WHERE l.insumo.id = :insumoId AND l.insumo.restaurante.id = :restauranteId AND l.insumo.ativo = true")
    BigDecimal somarEstoqueDisponivelPorInsumo(@Param("insumoId") Long insumoId,
                                               @Param("restauranteId") Long restauranteId);

    @Query("SELECT l.insumo.id, COALESCE(SUM(l.quantidadeDisponivel), 0) FROM Lote l " +
           "WHERE l.insumo.restaurante.id = :restauranteId AND l.insumo.ativo = true AND l.quantidadeDisponivel > 0 " +
           "GROUP BY l.insumo.id")
    List<Object[]> somarEstoqueDisponivelAgrupadoPorInsumo(@Param("restauranteId") Long restauranteId);

    boolean existsByNumeroLoteIgnoreCaseAndInsumoId(String numeroLote, Long insumoId);
}
