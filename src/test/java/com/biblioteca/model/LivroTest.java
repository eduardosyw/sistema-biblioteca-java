package com.biblioteca.model;

import com.biblioteca.exception.DadosInvalidosException;
import com.biblioteca.exception.LivroIndisponivelException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LivroTest {

    @Test
    void novoLivroComecaComTodosOsExemplaresDisponiveis() {
        Livro livro = Livro.novo("Clean Code", "Robert Martin", "123", 3);
        assertEquals(3, livro.getExemplaresDisponiveis());
    }

    @Test
    void emprestarReduzEDevolverAumentaOsExemplares() {
        Livro livro = Livro.novo("Clean Code", "Robert Martin", "123", 2);
        livro.emprestar();
        assertEquals(1, livro.getExemplaresDisponiveis());
        livro.devolver();
        assertEquals(2, livro.getExemplaresDisponiveis());
    }

    @Test
    void emprestarSemExemplarLancaLivroIndisponivelException() {
        Livro livro = Livro.novo("Clean Code", "Robert Martin", "123", 1);
        livro.emprestar();
        assertFalse(livro.temExemplarDisponivel());
        assertThrows(LivroIndisponivelException.class, livro::emprestar);
    }

    @Test
    void naoPermiteDevolverMaisQueOTotal() {
        Livro livro = Livro.novo("Clean Code", "Robert Martin", "123", 1);
        assertThrows(IllegalStateException.class, livro::devolver);
    }

    @Test
    void rejeitaDadosInvalidos() {
        assertThrows(DadosInvalidosException.class, () -> Livro.novo("", "Autor", "123", 1));
        assertThrows(DadosInvalidosException.class, () -> Livro.novo("Titulo", "Autor", "123", 0));
    }
}
