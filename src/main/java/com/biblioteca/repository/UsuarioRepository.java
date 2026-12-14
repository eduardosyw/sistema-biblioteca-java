package com.biblioteca.repository;

import com.biblioteca.model.Usuario;

public interface UsuarioRepository extends Repository<Usuario, Long> {

    void remover(long id);
}
