package com.senai.chamados.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.senai.chamados.entity.Prioridade;
import com.senai.chamados.entity.StatusChamado;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        String local,
        Prioridade prioridade,
        StatusChamado status,

        // Formato fixo, sem fracoes de segundo, para facilitar a leitura
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime dataAbertura,

        CategoriaResumoResponse categoria) {
}
