package com.biblioteca.model;

import com.biblioteca.exception.EmprestimoJaDevolvidoException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {

    private final Long id;
    private final long usuarioId;
    private final long livroId;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevista;
    private LocalDate dataDevolucao;

    public Emprestimo(Long id, long usuarioId, long livroId, LocalDate dataEmprestimo,
                      LocalDate dataPrevista, LocalDate dataDevolucao) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.livroId = livroId;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = dataDevolucao;
    }

    /** Novo empréstimo: o prazo vem das regras do perfil do usuário. */
    public static Emprestimo novo(Usuario usuario, Livro livro, LocalDate hoje) {
        return new Emprestimo(null, usuario.getId(), livro.getId(), hoje,
                hoje.plusDays(usuario.getPrazoEmprestimoDias()), null);
    }

    public boolean isDevolvido() {
        return dataDevolucao != null;
    }

    public void registrarDevolucao(LocalDate data) {
        if (isDevolvido()) {
            throw new EmprestimoJaDevolvidoException(id == null ? 0 : id);
        }
        this.dataDevolucao = data;
    }

    public long diasDeAtraso(LocalDate hoje) {
        LocalDate referencia = isDevolvido() ? dataDevolucao : hoje;
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevista, referencia));
    }

    public Long getId() { return id; }
    public long getUsuarioId() { return usuarioId; }
    public long getLivroId() { return livroId; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
}
