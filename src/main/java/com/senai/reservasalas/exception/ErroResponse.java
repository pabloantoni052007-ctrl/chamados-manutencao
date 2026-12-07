package com.senai.reservasalas.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp,
        Map<String, String> campos
) {
    public static ErroResponse of(HttpStatus status, String mensagem) {
        return of(status, mensagem, null);
    }

    public static ErroResponse of(HttpStatus status, String mensagem, Map<String, String> campos) {
        return new ErroResponse(status.value(), status.getReasonPhrase(), mensagem, LocalDateTime.now(), campos);
    }
}
