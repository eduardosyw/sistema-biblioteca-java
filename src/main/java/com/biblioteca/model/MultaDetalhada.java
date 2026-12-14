package com.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MultaDetalhada(
        long id,
        long emprestimoId,
        String usuarioNome,
        String livroTitulo,
        long diasAtraso,
        BigDecimal valor,
        boolean paga,
        LocalDate dataGeracao) {
}
