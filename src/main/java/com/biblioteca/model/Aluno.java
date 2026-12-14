package com.biblioteca.model;

public class Aluno extends Usuario {

    public Aluno(Long id, String nome, String email) {
        super(id, nome, email);
    }

    @Override
    public TipoUsuario getTipo() { return TipoUsuario.ALUNO; }

    @Override
    public int getPrazoEmprestimoDias() { return 14; }

    @Override
    public int getLimiteEmprestimos() { return 3; }
}
