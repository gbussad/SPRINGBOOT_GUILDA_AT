package com.guilda.aventureiros.repository;

import com.guilda.aventureiros.entity.PainelTaticoMissao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PainelTaticoRepository extends JpaRepository<PainelTaticoMissao, Long> {

    @Query("""
        SELECT p FROM PainelTaticoMissao p
        WHERE p.ultimaAtualizacao >= :dataLimite
        ORDER BY p.indiceProntidao DESC
        LIMIT 10
        """)
    List<PainelTaticoMissao> findTop10UltimosDias(@Param("dataLimite") LocalDateTime dataLimite);
}
