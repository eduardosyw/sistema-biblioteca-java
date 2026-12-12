package com.biblioteca.exception;

/** Lançada quando um valor que deve ser único (e-mail, ISBN) já existe no banco. */
public class RegistroDuplicadoException extends BibliotecaException {

    public RegistroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
