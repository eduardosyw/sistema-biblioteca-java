package com.biblioteca.service;

import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.model.Livro;
import com.biblioteca.repository.LivroRepository;

import java.util.List;

public class LivroService {

    private final LivroRepository livros;

    public LivroService(LivroRepository livros) {
        this.livros = livros;
    }

    public Livro cadastrar(String titulo, String autor, String isbn, int exemplares) {
        return livros.salvar(Livro.novo(titulo, autor, isbn, exemplares));
    }

    public List<Livro> listar() {
        return livros.listarTodos();
    }

    public void remover(long id) {
        livros.buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Livro", id));
        livros.remover(id);
    }
}
