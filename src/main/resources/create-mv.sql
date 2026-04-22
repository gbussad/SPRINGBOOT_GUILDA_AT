-- Cria a materialized view operacoes.mv_painel_tatico_missao
-- Execute este script UMA VEZ no banco, após o schema operacoes estar populado

CREATE MATERIALIZED VIEW IF NOT EXISTS operacoes.mv_painel_tatico_missao AS
SELECT
    m.id                                              AS missao_id,
    m.titulo,
    m.status,
    m.nivel_perigo,
    m.organizacao_id,
    COUNT(p.aventureiro_id)                           AS total_participantes,
    COALESCE(AVG(a.nivel), 0)                         AS nivel_medio_equipe,
    COALESCE(SUM(p.recompensa_ouro), 0)               AS total_recompensa,
    COUNT(CASE WHEN p.destaque = true THEN 1 END)     AS total_mvps,
    COUNT(c.aventureiro_id)                           AS participantes_com_companheiro,
    COALESCE(MAX(m.data_criacao), NOW())              AS ultima_atualizacao,
    -- Índice de prontidão: média ponderada de nível, mvps e participantes
    ROUND(
        CAST(
            COALESCE(AVG(a.nivel), 0) * 0.4
            + COUNT(CASE WHEN p.destaque = true THEN 1 END) * 5.0
            + COUNT(p.aventureiro_id) * 2.0
        AS NUMERIC), 2
    )                                                 AS indice_prontidao
FROM operacoes.missao m
LEFT JOIN operacoes.participacao_missao p ON p.missao_id = m.id
LEFT JOIN operacoes.aventureiro a         ON a.id = p.aventureiro_id
LEFT JOIN operacoes.companheiro c         ON c.aventureiro_id = a.id
GROUP BY m.id, m.titulo, m.status, m.nivel_perigo, m.organizacao_id, m.data_criacao;

-- Cria índice para melhorar performance nas consultas
CREATE INDEX IF NOT EXISTS idx_mv_ultima_atualizacao
    ON operacoes.mv_painel_tatico_missao (ultima_atualizacao);

CREATE INDEX IF NOT EXISTS idx_mv_indice_prontidao
    ON operacoes.mv_painel_tatico_missao (indice_prontidao DESC);
