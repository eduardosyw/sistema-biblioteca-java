package com.biblioteca.exception;

/** Lançada quando o usuário já atingiu o limite de empréstimos simultâneos do seu perfil. */
public class LimiteEmprestimosException extends BibliotecaException {

    public LimiteEmprestimosException(String nome, int limite) {
        super(nome + " já atingiu o limite de " + limite + " empréstimos simultâneos.");
    }
}
