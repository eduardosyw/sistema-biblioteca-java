package com.biblioteca.repository;

import com.biblioteca.model.Livro;

import java.util.Optional;

public interface LivroRepository extends Repository<Livro, Long> {

    Optional<Livro> buscarPorIdComTravamento(long id);

    void remover(long id);
}
