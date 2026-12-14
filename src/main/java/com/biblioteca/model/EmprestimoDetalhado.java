package com.biblioteca.model;

import java.time.LocalDate;

public record EmprestimoDetalhado(
        long id,
        long usuarioId,
        String usuarioNome,
        long livroId,
        String livroTitulo,
        LocalDate dataEmprestimo,
        LocalDate dataPrevista,
        LocalDate dataDevolucao,
        long diasAtraso) {
}
