-- =====================================================================
-- Sistema de Biblioteca - esquema do banco (PostgreSQL)
--
-- Relacionamentos (chaves estrangeiras):
--   usuario 1 ─── N emprestimo N ─── 1 livro
--   emprestimo 1 ─── 0..1 multa      (multa só existe se houve atraso)
-- =====================================================================

DROP TABLE IF EXISTS multa      CASCADE;
DROP TABLE IF EXISTS emprestimo CASCADE;
DROP TABLE IF EXISTS livro      CASCADE;
DROP TABLE IF EXISTS usuario    CASCADE;

CREATE TABLE usuario (
    id     BIGSERIAL    PRIMARY KEY,
    nome   VARCHAR(120) NOT NULL,
    email  VARCHAR(120) NOT NULL,
    tipo   VARCHAR(10)  NOT NULL,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_tipo  CHECK (tipo IN ('ALUNO', 'PROFESSOR'))
);

CREATE TABLE livro (
    id                      BIGSERIAL    PRIMARY KEY,
    titulo                  VARCHAR(200) NOT NULL,
    autor                   VARCHAR(120) NOT NULL,
    isbn                    VARCHAR(20)  NOT NULL,
    exemplares_total        INTEGER      NOT NULL,
    exemplares_disponiveis  INTEGER      NOT NULL,
    CONSTRAINT uq_livro_isbn        UNIQUE (isbn),
    CONSTRAINT ck_livro_exemplares  CHECK (
        exemplares_total > 0
        AND exemplares_disponiveis BETWEEN 0 AND exemplares_total
    )
);

CREATE TABLE emprestimo (
    id               BIGSERIAL PRIMARY KEY,
    usuario_id       BIGINT    NOT NULL REFERENCES usuario (id),
    livro_id         BIGINT    NOT NULL REFERENCES livro (id),
    data_emprestimo  DATE      NOT NULL,
    data_prevista    DATE      NOT NULL,   -- prazo para devolver
    data_devolucao   DATE,                 -- NULL = ainda não devolvido
    CONSTRAINT ck_emprestimo_datas CHECK (
        data_prevista >= data_emprestimo
        AND (data_devolucao IS NULL OR data_devolucao >= data_emprestimo)
    )
);

CREATE TABLE multa (
    id            BIGSERIAL     PRIMARY KEY,
    emprestimo_id BIGINT        NOT NULL UNIQUE REFERENCES emprestimo (id),
    valor         NUMERIC(10,2) NOT NULL CHECK (valor > 0),
    paga          BOOLEAN       NOT NULL DEFAULT FALSE,
    data_geracao  DATE          NOT NULL
);

CREATE INDEX idx_emprestimo_usuario ON emprestimo (usuario_id);
CREATE INDEX idx_emprestimo_livro   ON emprestimo (livro_id);
