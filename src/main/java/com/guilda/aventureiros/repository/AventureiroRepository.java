package com.guilda.aventureiros.repository;

import com.guilda.aventureiros.entity.Aventureiro;
import com.guilda.aventureiros.entity.enums.ClasseAventureiro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AventureiroRepository extends JpaRepository<Aventureiro, Long> {

    @Query("""
        SELECT a FROM Aventureiro a LEFT JOIN FETCH a.companheiro
        WHERE (:ativo IS NULL OR a.ativo = :ativo)
          AND (:classe IS NULL OR a.classe = :classe)
          AND (:nivelMinimo IS NULL OR a.nivel >= :nivelMinimo)
        """)
    Page<Aventureiro> buscarComFiltros(
        @Param("ativo") Boolean ativo,
        @Param("classe") ClasseAventureiro classe,
        @Param("nivelMinimo") Integer nivelMinimo,
        Pageable pageable);

    @Query("SELECT a FROM Aventureiro a LEFT JOIN FETCH a.companheiro WHERE a.id = :id")
    Optional<Aventureiro> findByIdComCompanheiro(@Param("id") Long id);

    Page<Aventureiro> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
}
