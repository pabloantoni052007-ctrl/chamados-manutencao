CREATE TABLE reserva (
    id                       BIGSERIAL    PRIMARY KEY,
    responsavel              VARCHAR(150) NOT NULL,
    email_responsavel        VARCHAR(150) NOT NULL,
    quantidade_participantes INTEGER      NOT NULL,
    data_hora_inicio         TIMESTAMP    NOT NULL,
    data_hora_fim            TIMESTAMP    NOT NULL,
    finalidade               VARCHAR(255) NOT NULL,
    status                   VARCHAR(20)  NOT NULL,
    sala_id                  BIGINT       NOT NULL,
    CONSTRAINT fk_reserva_sala FOREIGN KEY (sala_id) REFERENCES sala (id),
    CONSTRAINT ck_reserva_participantes CHECK (quantidade_participantes > 0),
    CONSTRAINT ck_reserva_status CHECK (status IN ('AGENDADA', 'CANCELADA', 'CONCLUIDA')),
    CONSTRAINT ck_reserva_periodo CHECK (data_hora_inicio < data_hora_fim)
);

-- Acelera a verificação de conflito (sala + status) e os filtros da listagem
CREATE INDEX idx_reserva_sala_status ON reserva (sala_id, status);
