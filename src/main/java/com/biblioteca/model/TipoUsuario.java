package com.biblioteca.model;

/** Perfis de usuário. Cada perfil sabe criar o objeto concreto correspondente. */
public enum TipoUsuario {
    ALUNO {
        @Override
        public Usuario criar(Long id, String nome, String email) {
            return new Aluno(id, nome, email);
        }
    },
    PROFESSOR {
        @Override
        public Usuario criar(Long id, String nome, String email) {
            return new Professor(id, nome, email);
        }
    };

    public abstract Usuario criar(Long id, String nome, String email);
}
