package com.biblioteca.model;

import com.biblioteca.exception.DadosInvalidosException;

public abstract class Usuario {

    private final Long id;
    private final String nome;
    private final String email;

    protected Usuario(Long id, String nome, String email) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome do usuário é obrigatório.");
        }
        String emailLimpo = email == null ? "" : email.trim().toLowerCase();
        if (!emailLimpo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DadosInvalidosException("E-mail inválido.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.email = emailLimpo;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }

    public abstract TipoUsuario getTipo();

    /** Quantos dias o usuário pode ficar com o livro. */
    public abstract int getPrazoEmprestimoDias();

    /** Quantos livros o usuário pode ter emprestados ao mesmo tempo. */
    public abstract int getLimiteEmprestimos();
}
