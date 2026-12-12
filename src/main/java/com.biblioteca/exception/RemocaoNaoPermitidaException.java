package com.biblioteca.exception;

/** Lançada ao remover um registro que ainda é referenciado por outro (ex.: usuário com empréstimos). */
public class RemocaoNaoPermitidaException extends BibliotecaException {

    public RemocaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
