CREATE SCHEMA IF NOT EXISTS aventura;

CREATE TABLE IF NOT EXISTS aventura.aventureiro (
    id              BIGSERIAL PRIMARY KEY,
    organizacao_id  BIGINT       NOT NULL REFERENCES audit.organizacoes(id),
    usuario_id      BIGINT       NOT NULL REFERENCES audit.usuarios(id),
    nome            VARCHAR(120) NOT NULL,
    classe          VARCHAR(30)  NOT NULL,
    nivel           INTEGER      NOT NULL CHECK (nivel >= 1),
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aventura.companheiro (
    id              BIGSERIAL PRIMARY KEY,
    aventureiro_id  BIGINT       NOT NULL UNIQUE REFERENCES aventura.aventureiro(id) ON DELETE CASCADE,
    nome            VARCHAR(120) NOT NULL,
    especie         VARCHAR(30)  NOT NULL,
    lealdade        INTEGER      NOT NULL CHECK (lealdade >= 0 AND lealdade <= 100)
);

CREATE TABLE IF NOT EXISTS aventura.missao (
    id              BIGSERIAL PRIMARY KEY,
    organizacao_id  BIGINT       NOT NULL REFERENCES audit.organizacoes(id),
    titulo          VARCHAR(150) NOT NULL,
    nivel_perigo    VARCHAR(30)  NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'PLANEJADA',
    criado_em       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    inicio_em       TIMESTAMPTZ,
    termino_em      TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS aventura.participacao_missao (
    missao_id       BIGINT        NOT NULL REFERENCES aventura.missao(id),
    aventureiro_id  BIGINT        NOT NULL REFERENCES aventura.aventureiro(id),
    papel           VARCHAR(30)   NOT NULL,
    recompensa_ouro NUMERIC(10,2) DEFAULT 0,
    destaque        BOOLEAN       NOT NULL DEFAULT FALSE,
    registrado_em   TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    PRIMARY KEY (missao_id, aventureiro_id)
);
