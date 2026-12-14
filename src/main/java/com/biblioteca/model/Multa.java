package com.biblioteca.model;

import com.biblioteca.exception.MultaJaPagaException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Multa {

    public static final BigDecimal VALOR_POR_DIA = new BigDecimal("1.00");

    private final Long id;
    private final long emprestimoId;
    private final BigDecimal valor;
    private boolean paga;
    private final LocalDate dataGeracao;

    public Multa(Long id, long emprestimoId, BigDecimal valor, boolean paga, LocalDate dataGeracao) {
        this.id = id;
        this.emprestimoId = emprestimoId;
        this.valor = valor;
        this.paga = paga;
        this.dataGeracao = dataGeracao;
    }

    public static Multa gerar(long emprestimoId, long diasDeAtraso, LocalDate hoje) {
        return new Multa(null, emprestimoId, calcularValor(diasDeAtraso), false, hoje);
    }
    
    public static BigDecimal calcularValor(long diasDeAtraso) {
        return VALOR_POR_DIA.multiply(BigDecimal.valueOf(Math.max(0, diasDeAtraso)));
    }

    public void pagar() {
        if (paga) {
            throw new MultaJaPagaException(id == null ? 0 : id);
        }
        paga = true;
    }

    public Long getId() { return id; }
    public long getEmprestimoId() { return emprestimoId; }
    public BigDecimal getValor() { return valor; }
    public boolean isPaga() { return paga; }
    public LocalDate getDataGeracao() { return dataGeracao; }
}
