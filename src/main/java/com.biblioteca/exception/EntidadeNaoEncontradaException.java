package com.biblioteca.exception;

/** Lançada quando um registro buscado por id não existe. */
public class EntidadeNaoEncontradaException extends BibliotecaException {

    public EntidadeNaoEncontradaException(String entidade, long id) {
        super(entidade + " com id " + id + " não encontrado(a).");
    }
}