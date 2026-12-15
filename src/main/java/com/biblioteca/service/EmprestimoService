package com.biblioteca.service;

import com.biblioteca.exception.DadosInvalidosException;
import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.exception.LimiteEmprestimosException;
import com.biblioteca.exception.UsuarioComMultaPendenteException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.EmprestimoDetalhado;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Multa;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.EmprestimoRepository;
import com.biblioteca.repository.LivroRepository;
import com.biblioteca.repository.MultaRepository;
import com.biblioteca.repository.Transacao;
import com.biblioteca.repository.UsuarioRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class EmprestimoService {

    private final UsuarioRepository usuarios;
    private final LivroRepository livros;
    private final EmprestimoRepository emprestimos;
    private final MultaRepository multas;
    private final Transacao transacao;
    private final Clock relogio;

    public EmprestimoService(UsuarioRepository usuarios, LivroRepository livros,
                             EmprestimoRepository emprestimos, MultaRepository multas,
                             Transacao transacao, Clock relogio) {
        this.usuarios = usuarios;
        this.livros = livros;
        this.emprestimos = emprestimos;
        this.multas = multas;
        this.transacao = transacao;
        this.relogio = relogio;
    }

    public Emprestimo emprestar(long usuarioId, long livroId) {
        return transacao.executar(() -> {
            Usuario usuario = usuarios.buscarPorId(usuarioId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", usuarioId));
            Livro livro = livros.buscarPorIdComTravamento(livroId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Livro", livroId));

            if (multas.existeMultaPendenteDoUsuario(usuarioId)) {
                throw new UsuarioComMultaPendenteException(usuario.getNome());
            }
            if (emprestimos.contarAtivosDoUsuario(usuarioId) >= usuario.getLimiteEmprestimos()) {
                throw new LimiteEmprestimosException(usuario.getNome(), usuario.getLimiteEmprestimos());
            }
            if (emprestimos.usuarioJaTemLivro(usuarioId, livroId)) {
                throw new DadosInvalidosException(
                        usuario.getNome() + " já está com um exemplar de \"" + livro.getTitulo() + "\".");
            }

            livro.emprestar();
            livros.salvar(livro);
            return emprestimos.salvar(Emprestimo.novo(usuario, livro, hoje()));
        });
    }

    public Emprestimo devolver(long emprestimoId) {
        return transacao.executar(() -> {
            Emprestimo emprestimo = emprestimos.buscarPorId(emprestimoId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Empréstimo", emprestimoId));
            Livro livro = livros.buscarPorIdComTravamento(emprestimo.getLivroId())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Livro", emprestimo.getLivroId()));

            emprestimo.registrarDevolucao(hoje());
            livro.devolver();

            emprestimos.salvar(emprestimo);
            livros.salvar(livro);

            long diasDeAtraso = emprestimo.diasDeAtraso(hoje());
            if (diasDeAtraso > 0) {
                multas.salvar(Multa.gerar(emprestimoId, diasDeAtraso, hoje()));
            }
            return emprestimo;
        });
    }

    public List<EmprestimoDetalhado> listar(boolean apenasAtivos) {
        return emprestimos.listarDetalhados(apenasAtivos);
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}
