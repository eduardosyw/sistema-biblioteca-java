package com.biblioteca.exception;

/** Lançada quando um usuário com multa em aberto tenta pegar outro livro. */
public class UsuarioComMultaPendenteException extends BibliotecaException {

    public UsuarioComMultaPendenteException(String nome) {
        super(nome + " possui multa pendente. Quite a multa antes de pegar outro livro.");
    }
}
