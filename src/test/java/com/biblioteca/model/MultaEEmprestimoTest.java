package com.biblioteca.model;

import com.biblioteca.exception.EmprestimoJaDevolvidoException;
import com.biblioteca.exception.MultaJaPagaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MultaEEmprestimoTest {

    private static final LocalDate EMPRESTADO = LocalDate.of(2026, 1, 1);
    private static final LocalDate PREVISTA = LocalDate.of(2026, 1, 15);

    private Emprestimo emprestimo() {
        return new Emprestimo(1L, 1, 1, EMPRESTADO, PREVISTA, null);
    }

    @Test
    void multaCobraUmRealPorDia() {
        assertEquals(new BigDecimal("5.00"), Multa.calcularValor(5));
        assertEquals(new BigDecimal("0.00"), Multa.calcularValor(0));
    }

    @Test
    void diasDeAtrasoNuncaSaoNegativos() {
        assertEquals(0, emprestimo().diasDeAtraso(LocalDate.of(2026, 1, 10)));
        assertEquals(0, emprestimo().diasDeAtraso(PREVISTA));
        assertEquals(3, emprestimo().diasDeAtraso(LocalDate.of(2026, 1, 18)));
    }

    @Test
    void emprestimoDevolvidoContaAtrasoAteADevolucao() {
        Emprestimo e = emprestimo();
        e.registrarDevolucao(LocalDate.of(2026, 1, 20));
        // "hoje" muito depois não muda o atraso de quem já devolveu
        assertEquals(5, e.diasDeAtraso(LocalDate.of(2026, 6, 1)));
    }

    @Test
    void naoPermiteDevolverDuasVezes() {
        Emprestimo e = emprestimo();
        e.registrarDevolucao(PREVISTA);
        assertThrows(EmprestimoJaDevolvidoException.class, () -> e.registrarDevolucao(PREVISTA));
    }

    @Test
    void naoPermitePagarMultaDuasVezes() {
        Multa multa = Multa.gerar(1, 3, PREVISTA);
        multa.pagar();
        assertTrue(multa.isPaga());
        assertThrows(MultaJaPagaException.class, multa::pagar);
    }

    @Test
    void prazoDoEmprestimoDependeDoPerfilDoUsuario() {
        Livro livro = new Livro(1L, "Livro", "Autor", "123", 1, 1);
        Emprestimo aluno = Emprestimo.novo(new Aluno(1L, "Ana", "ana@email.com"), livro, EMPRESTADO);
        Emprestimo prof = Emprestimo.novo(new Professor(2L, "Carla", "carla@email.com"), livro, EMPRESTADO);
        assertEquals(EMPRESTADO.plusDays(14), aluno.getDataPrevista());
        assertEquals(EMPRESTADO.plusDays(30), prof.getDataPrevista());
    }
}
