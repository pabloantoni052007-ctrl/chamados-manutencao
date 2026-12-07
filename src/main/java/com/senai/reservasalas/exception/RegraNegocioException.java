package com.senai.reservasalas.exception;

/** Requisição bem formada que viola uma regra de negócio (sala inativa, capacidade excedida) → 422. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
