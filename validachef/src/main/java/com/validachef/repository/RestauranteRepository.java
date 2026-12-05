package com.validachef.repository;

import com.validachef.entity.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    boolean existsByCnpj(String cnpj);

    List<Restaurante> findByAtivoTrueOrderByNomeAsc();
}
