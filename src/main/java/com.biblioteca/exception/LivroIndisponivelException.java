package com.biblioteca.exception;

/** Lançada ao tentar emprestar um livro que não tem exemplares disponíveis. */
public class LivroIndisponivelException extends BibliotecaException {

    public LivroIndisponivelException(String titulo) {
        super("O livro \"" + titulo + "\" não tem exemplares disponíveis no momento.");
    }
}
