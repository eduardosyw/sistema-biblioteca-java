package com.biblioteca.service;

import com.biblioteca.exception.DadosInvalidosException;
import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.model.TipoUsuario;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.UsuarioRepository;

import java.util.List;

public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario cadastrar(String nome, String email, TipoUsuario tipo) {
        if (tipo == null) {
            throw new DadosInvalidosException("O tipo do usuário (ALUNO ou PROFESSOR) é obrigatório.");
        }
        return usuarios.salvar(tipo.criar(null, nome, email));
    }

    public List<Usuario> listar() {
        return usuarios.listarTodos();
    }

    public void remover(long id) {
        usuarios.buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", id));
        usuarios.remover(id);
    }
}
