package com.biblioteca.model;

import com.biblioteca.exception.DadosInvalidosException;
import com.biblioteca.exception.LivroIndisponivelException;

public class Livro {

    private final Long id;
    private final String titulo;
    private final String autor;
    private final String isbn;
    private final int exemplaresTotal;
    private int exemplaresDisponiveis;

    public Livro(Long id, String titulo, String autor, String isbn,
                 int exemplaresTotal, int exemplaresDisponiveis) {
        if (titulo == null || titulo.isBlank()) {
            throw new DadosInvalidosException("O título é obrigatório.");
        }
        if (autor == null || autor.isBlank()) {
            throw new DadosInvalidosException("O autor é obrigatório.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new DadosInvalidosException("O ISBN é obrigatório.");
        }
        if (exemplaresTotal <= 0) {
            throw new DadosInvalidosException("A quantidade de exemplares deve ser maior que zero.");
        }
        if (exemplaresDisponiveis < 0 || exemplaresDisponiveis > exemplaresTotal) {
            throw new DadosInvalidosException("Exemplares disponíveis deve estar entre 0 e o total.");
        }
        this.id = id;
        this.titulo = titulo.trim();
        this.autor = autor.trim();
        this.isbn = isbn.trim();
        this.exemplaresTotal = exemplaresTotal;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public static Livro novo(String titulo, String autor, String isbn, int exemplares) {
        return new Livro(null, titulo, autor, isbn, exemplares, exemplares);
    }

    public boolean temExemplarDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    public void emprestar() {
        if (!temExemplarDisponivel()) {
            throw new LivroIndisponivelException(titulo);
        }
        exemplaresDisponiveis--;
    }

    public void devolver() {
        if (exemplaresDisponiveis >= exemplaresTotal) {
            throw new IllegalStateException("Todos os exemplares já estão na biblioteca.");
        }
        exemplaresDisponiveis++;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public int getExemplaresTotal() { return exemplaresTotal; }
    public int getExemplaresDisponiveis() { return exemplaresDisponiveis; }
}
