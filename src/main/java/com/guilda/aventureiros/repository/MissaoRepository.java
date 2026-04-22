package com.guilda.aventureiros.repository;

import com.guilda.aventureiros.entity.Missao;
import com.guilda.aventureiros.entity.enums.NivelPerigo;
import com.guilda.aventureiros.entity.enums.StatusMissao;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface MissaoRepository extends JpaRepository<Missao, Long>, JpaSpecificationExecutor<Missao> {

    @Query("SELECT m FROM Missao m LEFT JOIN FETCH m.participacoes p LEFT JOIN FETCH p.aventureiro WHERE m.id = :id")
    Optional<Missao> findByIdComParticipantes(@Param("id") Long id);

    @Query("""
        SELECT m.id, m.titulo, m.status, COUNT(p), SUM(p.recompensaOuro),
               MIN(m.criadoEm), MAX(m.criadoEm)
        FROM Missao m LEFT JOIN m.participacoes p
        WHERE (:inicio IS NULL OR m.criadoEm >= :inicio)
          AND (:fim IS NULL OR m.criadoEm <= :fim)
        GROUP BY m.id, m.titulo, m.status
        ORDER BY COUNT(p) DESC
        """)
    List<Object[]> relatorioMissoesNoPeriodo(
        @Param("inicio") OffsetDateTime inicio,
        @Param("fim") OffsetDateTime fim);

    static Specification<Missao> comStatus(StatusMissao status) {
        return (r, q, cb) -> status == null ? null : cb.equal(r.get("status"), status);
    }

    static Specification<Missao> comNivelPerigo(NivelPerigo nivelPerigo) {
        return (r, q, cb) -> nivelPerigo == null ? null : cb.equal(r.get("nivelPerigo"), nivelPerigo);
    }

    static Specification<Missao> aPartirDe(OffsetDateTime inicio) {
        return (r, q, cb) -> inicio == null ? null : cb.greaterThanOrEqualTo(r.get("criadoEm"), inicio);
    }

    static Specification<Missao> ate(OffsetDateTime fim) {
        return (r, q, cb) -> fim == null ? null : cb.lessThanOrEqualTo(r.get("criadoEm"), fim);
    }
}
