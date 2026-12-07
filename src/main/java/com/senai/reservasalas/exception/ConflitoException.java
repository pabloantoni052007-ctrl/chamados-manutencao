package com.senai.reservasalas.exception;

/** Conflito com o estado atual do recurso (horário ocupado, cancelamento inválido) → 409. */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
