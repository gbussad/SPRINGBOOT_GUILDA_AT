package com.guilda.aventureiros.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class MaterializedViewInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MaterializedViewInitializer.class);
    private final JdbcTemplate jdbc;

    public MaterializedViewInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables " +
                "WHERE table_schema = 'operacoes' AND table_name = 'mv_painel_tatico_missao'",
                Integer.class);

            if (count != null && count > 0) {
                jdbc.execute("REFRESH MATERIALIZED VIEW operacoes.mv_painel_tatico_missao");
                log.info("Materialized view atualizada.");
                return;
            }

            jdbc.execute("""
                CREATE MATERIALIZED VIEW operacoes.mv_painel_tatico_missao AS
                SELECT
                    m.id AS missao_id, m.titulo, m.status, m.nivel_perigo, m.organizacao_id,
                    COUNT(p.aventureiro_id) AS total_participantes,
                    COALESCE(AVG(a.nivel), 0) AS nivel_medio_equipe,
                    COALESCE(SUM(p.recompensa_ouro), 0) AS total_recompensa,
                    COUNT(CASE WHEN p.destaque = true THEN 1 END) AS total_mvps,
                    COUNT(CASE WHEN c.aventureiro_id IS NOT NULL THEN 1 END) AS participantes_com_companheiro,
                    COALESCE(MAX(m.data_criacao), NOW()) AS ultima_atualizacao,
                    COALESCE((COUNT(p.aventureiro_id) * 10 + COALESCE(AVG(a.nivel), 0) * 5 +
                        COUNT(CASE WHEN p.destaque = true THEN 1 END) * 20), 0) AS indice_prontidao
                FROM operacoes.missao m
                LEFT JOIN operacoes.participacao_missao p ON p.missao_id = m.id
                LEFT JOIN operacoes.aventureiro a ON a.id = p.aventureiro_id
                LEFT JOIN operacoes.companheiro c ON c.aventureiro_id = a.id
                GROUP BY m.id, m.titulo, m.status, m.nivel_perigo, m.organizacao_id, m.data_criacao
                WITH NO DATA
                """);
            jdbc.execute("REFRESH MATERIALIZED VIEW operacoes.mv_painel_tatico_missao");
            log.info("Materialized view criada e populada.");
        } catch (Exception e) {
            log.warn("Não foi possível criar/atualizar a materialized view: {}", e.getMessage());
        }
    }
}
