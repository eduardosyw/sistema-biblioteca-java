package com.biblioteca.exception;

/** Lançada ao tentar devolver um empréstimo que já foi devolvido. */
public class EmprestimoJaDevolvidoException extends BibliotecaException {

    public EmprestimoJaDevolvidoException(long id) {
        super("O empréstimo " + id + " já foi devolvido.");
    }
}
