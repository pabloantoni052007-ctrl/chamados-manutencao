package com.senai.chamados.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

// Corpo padrao de todas as respostas de erro da API
public record ErroResponse(
        int status,
        String erro,
        String mensagem,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp,

        // So aparece no JSON quando ha erros de validacao (nos outros casos fica null e e omitido)
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Map<String, String> campos) {
}
