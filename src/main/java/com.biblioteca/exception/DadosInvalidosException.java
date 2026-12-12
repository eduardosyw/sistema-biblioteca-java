package com.biblioteca.exception;

/** Lançada quando os dados informados violam uma regra de validação (campo vazio, número negativo...). */
public class DadosInvalidosException extends BibliotecaException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
