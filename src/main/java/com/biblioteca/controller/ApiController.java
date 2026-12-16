package com.biblioteca.controller;

import com.biblioteca.exception.BibliotecaException;
import com.biblioteca.exception.DadosInvalidosException;
import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.exception.ErroDeAcessoADadosException;
import com.biblioteca.model.TipoUsuario;
import com.biblioteca.service.EmprestimoService;
import com.biblioteca.service.LivroService;
import com.biblioteca.service.MultaService;
import com.biblioteca.service.UsuarioService;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.Map;

public class ApiController {

    record NovoLivro(String titulo, String autor, String isbn, Integer exemplares) {}
    record NovoUsuario(String nome, String email, String tipo) {}
    record NovoEmprestimo(Long usuarioId, Long livroId) {}

    private final LivroService livros;
    private final UsuarioService usuarios;
    private final EmprestimoService emprestimos;
    private final MultaService multas;

    public ApiController(LivroService livros, UsuarioService usuarios,
                         EmprestimoService emprestimos, MultaService multas) {
        this.livros = livros;
        this.usuarios = usuarios;
        this.emprestimos = emprestimos;
        this.multas = multas;
    }

    public void registrarRotas(Javalin app) {
        // Livros
        app.get("/api/livros", ctx -> ctx.json(livros.listar()));
        app.post("/api/livros", this::criarLivro);
        app.delete("/api/livros/{id}", ctx -> {
            livros.remover(idDoCaminho(ctx));
            ctx.status(HttpStatus.NO_CONTENT);
        });

        // Usuários
        app.get("/api/usuarios", ctx -> ctx.json(usuarios.listar()));
        app.post("/api/usuarios", this::criarUsuario);
        app.delete("/api/usuarios/{id}", ctx -> {
            usuarios.remover(idDoCaminho(ctx));
            ctx.status(HttpStatus.NO_CONTENT);
        });

        // Empréstimos
        app.get("/api/emprestimos", ctx ->
                ctx.json(emprestimos.listar("true".equals(ctx.queryParam("apenasAtivos")))));
        app.post("/api/emprestimos", this::criarEmprestimo);
        app.post("/api/emprestimos/{id}/devolucao", ctx ->
                ctx.json(emprestimos.devolver(idDoCaminho(ctx))));

        // Multas
        app.get("/api/multas", ctx -> ctx.json(multas.listar()));
        app.post("/api/multas/{id}/pagamento", ctx -> ctx.json(multas.pagar(idDoCaminho(ctx))));

        registrarTratamentoDeErros(app);
    }

    private void criarLivro(Context ctx) {
        NovoLivro body = ctx.bodyAsClass(NovoLivro.class);
        if (body.exemplares() == null) {
            throw new DadosInvalidosException("A quantidade de exemplares é obrigatória.");
        }
        var livro = livros.cadastrar(body.titulo(), body.autor(), body.isbn(), body.exemplares());
        ctx.status(HttpStatus.CREATED).json(livro);
    }

    private void criarUsuario(Context ctx) {
        NovoUsuario body = ctx.bodyAsClass(NovoUsuario.class);
        TipoUsuario tipo;
        try {
            tipo = TipoUsuario.valueOf(String.valueOf(body.tipo()).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException("Tipo de usuário inválido. Use ALUNO ou PROFESSOR.");
        }
        var usuario = usuarios.cadastrar(body.nome(), body.email(), tipo);
        ctx.status(HttpStatus.CREATED).json(usuario);
    }

    private void criarEmprestimo(Context ctx) {
        NovoEmprestimo body = ctx.bodyAsClass(NovoEmprestimo.class);
        if (body.usuarioId() == null || body.livroId() == null) {
            throw new DadosInvalidosException("Informe o usuário e o livro.");
        }
        var emprestimo = emprestimos.emprestar(body.usuarioId(), body.livroId());
        ctx.status(HttpStatus.CREATED).json(emprestimo);
    }

    private long idDoCaminho(Context ctx) {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("Id inválido.");
        }
    }

    /** Mapeia cada tipo de exceção para o código HTTP correto. */
    private void registrarTratamentoDeErros(Javalin app) {
        app.exception(EntidadeNaoEncontradaException.class, (e, ctx) -> erro(ctx, HttpStatus.NOT_FOUND, e.getMessage()));
        app.exception(DadosInvalidosException.class, (e, ctx) -> erro(ctx, HttpStatus.BAD_REQUEST, e.getMessage()));
        // Demais regras de negócio violadas (livro indisponível, multa pendente, duplicado...): 409 Conflict
        app.exception(BibliotecaException.class, (e, ctx) -> erro(ctx, HttpStatus.CONFLICT, e.getMessage()));
        app.exception(ErroDeAcessoADadosException.class, (e, ctx) -> {
            e.printStackTrace();
            erro(ctx, HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        });
        // JSON malformado ou campo com tipo errado
        app.exception(JsonProcessingException.class, (e, ctx) -> erro(ctx, HttpStatus.BAD_REQUEST, "JSON inválido na requisição."));
        app.exception(Exception.class, (e, ctx) -> {
            e.printStackTrace();
            erro(ctx, HttpStatus.INTERNAL_SERVER_ERROR, "Erro inesperado no servidor.");
        });
    }

    private void erro(Context ctx, HttpStatus status, String mensagem) {
        ctx.status(status).json(Map.of("mensagem", mensagem));
    }
}
