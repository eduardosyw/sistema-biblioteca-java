package com.biblioteca.exception;

/** Lançada ao tentar pagar uma multa que já está paga. */
public class MultaJaPagaException extends BibliotecaException {

    public MultaJaPagaException(long id) {
        super("A multa " + id + " já está paga.");
    }
}
