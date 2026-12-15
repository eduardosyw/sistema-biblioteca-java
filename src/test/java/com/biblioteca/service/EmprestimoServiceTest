package com.biblioteca.service;

import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.exception.LimiteEmprestimosException;
import com.biblioteca.exception.LivroIndisponivelException;
import com.biblioteca.exception.UsuarioComMultaPendenteException;
import com.biblioteca.model.Aluno;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Multa;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.MultaRepository;
import com.biblioteca.repository.Transacao;
import com.biblioteca.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmprestimoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 3, 1);

    private UsuarioRepository usuarios;
    private LivroRepository livros;
    private EmprestimoRepository emprestimos;
    private MultaRepository multas;
    private EmprestimoService service;

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioRepository.class);
        livros = mock(LivroRepository.class);
        emprestimos = mock(EmprestimoRepository.class);
        multas = mock(MultaRepository.class);

        Transacao semTransacao = new Transacao() {
            @Override
            public <T> T executar(Supplier<T> acao) {
                return acao.get();
            }
        };
        Clock relogio = Clock.fixed(HOJE.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new EmprestimoService(usuarios, livros, emprestimos, multas, semTransacao, relogio);

        when(usuarios.buscarPorId(1L)).thenReturn(Optional.of(new Aluno(1L, "Ana", "ana@email.com")));
        when(livros.buscarPorIdComTravamento(10L))
                .thenReturn(Optional.of(new Livro(10L, "Clean Code", "Martin", "123", 2, 2)));
        when(emprestimos.salvar(any(Emprestimo.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void emprestaComPrazoDoPerfilEBaixaOExemplar() {
        Emprestimo e = service.emprestar(1L, 10L);

        assertEquals(HOJE, e.getDataEmprestimo());
        assertEquals(HOJE.plusDays(14), e.getDataPrevista());

        ArgumentCaptor<Livro> livro = ArgumentCaptor.forClass(Livro.class);
        verify(livros).salvar(livro.capture());
        assertEquals(1, livro.getValue().getExemplaresDisponiveis());
    }

    @Test
    void livroSemExemplarLancaLivroIndisponivelEnaoGravaNada() {
        when(livros.buscarPorIdComTravamento(10L))
                .thenReturn(Optional.of(new Livro(10L, "Clean Code", "Martin", "123", 1, 0)));

        assertThrows(LivroIndisponivelException.class, () -> service.emprestar(1L, 10L));
        verify(emprestimos, never()).salvar(any());
    }

    @Test
    void usuarioNoLimiteNaoPodeEmprestar() {
        when(emprestimos.contarAtivosDoUsuario(1L)).thenReturn(3);

        assertThrows(LimiteEmprestimosException.class, () -> service.emprestar(1L, 10L));
        verify(emprestimos, never()).salvar(any());
    }

    @Test
    void usuarioComMultaPendenteNaoPodeEmprestar() {
        when(multas.existeMultaPendenteDoUsuario(1L)).thenReturn(true);

        assertThrows(UsuarioComMultaPendenteException.class, () -> service.emprestar(1L, 10L));
        verify(emprestimos, never()).salvar(any());
    }

    @Test
    void usuarioInexistenteLancaEntidadeNaoEncontrada() {
        assertThrows(EntidadeNaoEncontradaException.class, () -> service.emprestar(99L, 10L));
    }

    @Test
    void devolucaoNoPrazoNaoGeraMulta() {
        Emprestimo aberto = new Emprestimo(5L, 1, 10, HOJE.minusDays(5), HOJE.plusDays(9), null);
        when(emprestimos.buscarPorId(5L)).thenReturn(Optional.of(aberto));
        when(livros.buscarPorIdComTravamento(10L))
                .thenReturn(Optional.of(new Livro(10L, "Clean Code", "Martin", "123", 2, 1)));

        service.devolver(5L);

        assertTrue(aberto.isDevolvido());
        verify(multas, never()).salvar(any());
    }

    @Test
    void devolucaoAtrasadaGeraMultaDeUmRealPorDia() {
        Emprestimo atrasado = new Emprestimo(5L, 1, 10, HOJE.minusDays(20), HOJE.minusDays(6), null);
        when(emprestimos.buscarPorId(5L)).thenReturn(Optional.of(atrasado));
        when(livros.buscarPorIdComTravamento(10L))
                .thenReturn(Optional.of(new Livro(10L, "Clean Code", "Martin", "123", 2, 1)));

        service.devolver(5L);

        ArgumentCaptor<Multa> multa = ArgumentCaptor.forClass(Multa.class);
        verify(multas).salvar(multa.capture());
        assertEquals(0, new java.math.BigDecimal("6.00").compareTo(multa.getValue().getValor()));
        assertFalse(multa.getValue().isPaga());
    }
}
