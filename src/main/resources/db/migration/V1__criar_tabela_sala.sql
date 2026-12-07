CREATE TABLE sala (
    id          BIGSERIAL    PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    localizacao VARCHAR(150) NOT NULL,
    capacidade  INTEGER      NOT NULL,
    ativa       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_sala_capacidade CHECK (capacidade > 0)
);
