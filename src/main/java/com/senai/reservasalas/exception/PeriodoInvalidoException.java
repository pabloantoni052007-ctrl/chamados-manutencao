package com.senai.reservasalas.exception;

/** Data/hora de início igual ou posterior à de término → 400. */
public class PeriodoInvalidoException extends RuntimeException {

    public PeriodoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
