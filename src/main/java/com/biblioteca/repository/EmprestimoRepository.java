package com.biblioteca.repository;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.EmprestimoDetalhado;

import java.util.List;

public interface EmprestimoRepository extends Repository<Emprestimo, Long> {

    int contarAtivosDoUsuario(long usuarioId);

    boolean usuarioJaTemLivro(long usuarioId, long livroId);

    List<EmprestimoDetalhado> listarDetalhados(boolean apenasAtivos);
}
