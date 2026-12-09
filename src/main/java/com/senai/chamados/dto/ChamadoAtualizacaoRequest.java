package com.senai.chamados.dto;

import com.senai.chamados.entity.Prioridade;
import com.senai.chamados.entity.StatusChamado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Dados para atualizar um chamado (PUT): os mesmos do cadastro mais o status.
// A data de abertura nao entra aqui porque nunca muda.
public record ChamadoAtualizacaoRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String titulo,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotBlank(message = "O local é obrigatório")
        @Size(max = 150, message = "O local deve ter no máximo 150 caracteres")
        String local,

        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @NotNull(message = "A categoria é obrigatória")
        Long categoriaId,

        @NotNull(message = "O status é obrigatório")
        StatusChamado status) {
}
