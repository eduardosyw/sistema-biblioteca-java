package com.biblioteca.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {

    T salvar(T entidade);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();
}
