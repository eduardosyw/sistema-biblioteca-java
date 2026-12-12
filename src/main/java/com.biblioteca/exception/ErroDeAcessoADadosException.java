package com.biblioteca.exception;

/** Envolve falhas técnicas de banco (SQLException) sem vazar detalhes para o usuário final. */
public class ErroDeAcessoADadosException extends BibliotecaException {

    public ErroDeAcessoADadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
