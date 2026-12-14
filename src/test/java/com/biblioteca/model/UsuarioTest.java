package com.biblioteca.model;

import com.biblioteca.exception.DadosInvalidosException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void alunoTemPrazoDe14DiasELimiteDe3() {
        Usuario aluno = new Aluno(1L, "Ana", "ana@email.com");
        assertEquals(14, aluno.getPrazoEmprestimoDias());
        assertEquals(3, aluno.getLimiteEmprestimos());
        assertEquals(TipoUsuario.ALUNO, aluno.getTipo());
    }

    @Test
    void professorTemPrazoDe30DiasELimiteDe5() {
        Usuario professor = new Professor(2L, "Carla", "carla@email.com");
        assertEquals(30, professor.getPrazoEmprestimoDias());
        assertEquals(5, professor.getLimiteEmprestimos());
    }

    @Test
    void tipoCriaOObjetoConcretoCorreto() {
        assertInstanceOf(Professor.class, TipoUsuario.PROFESSOR.criar(1L, "Carla", "carla@email.com"));
        assertInstanceOf(Aluno.class, TipoUsuario.ALUNO.criar(1L, "Ana", "ana@email.com"));
    }

    @Test
    void rejeitaNomeVazioEEmailInvalido() {
        assertThrows(DadosInvalidosException.class, () -> new Aluno(null, "  ", "ana@email.com"));
        assertThrows(DadosInvalidosException.class, () -> new Aluno(null, "Ana", "email-invalido"));
    }

    @Test
    void normalizaEmailParaMinusculas() {
        assertEquals("ana@email.com", new Aluno(null, "Ana", "  ANA@Email.com ").getEmail());
    }
}
