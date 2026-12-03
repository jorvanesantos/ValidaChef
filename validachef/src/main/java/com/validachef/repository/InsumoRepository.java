package com.validachef.repository;

import com.validachef.entity.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {

    List<Insumo> findByRestauranteIdAndAtivoTrueOrderByNomeAsc(Long restauranteId);

    Optional<Insumo> findByIdAndRestauranteId(Long id, Long restauranteId);

    Optional<Insumo> findByNomeIgnoreCaseAndRestauranteId(String nome, Long restauranteId);

    boolean existsByNomeIgnoreCaseAndRestauranteIdAndIdNot(String nome, Long restauranteId, Long id);
}
