package com.guilda.aventureiros.repository;

import com.guilda.aventureiros.entity.ParticipacaoMissao;
import com.guilda.aventureiros.entity.ParticipacaoMissaoPK;
import com.guilda.aventureiros.entity.enums.StatusMissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ParticipacaoMissaoRepository extends JpaRepository<ParticipacaoMissao, ParticipacaoMissaoPK> {

    @Query("""
        SELECT p.aventureiro.id, p.aventureiro.nome, COUNT(p),
               SUM(p.recompensaOuro), COUNT(CASE WHEN p.destaque = true THEN 1 END)
        FROM ParticipacaoMissao p
        WHERE (:inicio IS NULL OR p.registradoEm >= :inicio)
          AND (:fim IS NULL OR p.registradoEm <= :fim)
          AND (:status IS NULL OR p.missao.status = :status)
        GROUP BY p.aventureiro.id, p.aventureiro.nome
        ORDER BY COUNT(p) DESC
        """)
    List<Object[]> ranking(
        @Param("inicio") OffsetDateTime inicio,
        @Param("fim") OffsetDateTime fim,
        @Param("status") StatusMissao status);
}
