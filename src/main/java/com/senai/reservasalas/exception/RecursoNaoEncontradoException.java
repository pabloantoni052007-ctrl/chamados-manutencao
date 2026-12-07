package com.senai.reservasalas.exception;

/** Sala ou reserva inexistente → 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
