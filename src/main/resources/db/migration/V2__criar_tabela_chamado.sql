CREATE TABLE chamado (
    id            BIGSERIAL    PRIMARY KEY,
    titulo        VARCHAR(150) NOT NULL,
    descricao     VARCHAR(500),
    local         VARCHAR(150) NOT NULL,
    prioridade    VARCHAR(10)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    data_abertura TIMESTAMP    NOT NULL,
    categoria_id  BIGINT       NOT NULL,
    -- Os CHECKs garantem no banco os mesmos valores dos enums Java
    CONSTRAINT ck_chamado_prioridade CHECK (prioridade IN ('BAIXA', 'MEDIA', 'ALTA')),
    CONSTRAINT ck_chamado_status CHECK (status IN ('ABERTO', 'EM_ATENDIMENTO', 'CONCLUIDO')),
    CONSTRAINT fk_chamado_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);
