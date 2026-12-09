package com.senai.chamados.exception;

// Lancada pelo service quando um id informado nao existe no banco; vira HTTP 404 no GlobalExceptionHandler
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
