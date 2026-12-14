package com.biblioteca.model;

public class Professor extends Usuario {

    public Professor(Long id, String nome, String email) {
        super(id, nome, email);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.PROFESSOR; }

    @Override
    public int getPrazoEmprestimoDias() { return 30; }

    @Override
    public int getLimiteEmprestimos() { return 5; }
}
