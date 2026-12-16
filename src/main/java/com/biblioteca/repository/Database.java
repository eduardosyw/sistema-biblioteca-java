package com.biblioteca.repository;

import com.biblioteca.config.Config;
import com.biblioteca.exception.ErroDeAcessoADadosException;
import com.biblioteca.exception.RegistroDuplicadoException;
import com.biblioteca.exception.RemocaoNaoPermitidaException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

 //Porta de entrada para o PostgreSQL: mantém um pool de conexões e controla transações.

public class Database implements Transacao, AutoCloseable {

    private static final String VIOLACAO_UNICIDADE = "23505";
    private static final String VIOLACAO_CHAVE_ESTRANGEIRA = "23503";

    private final HikariDataSource pool;
    private final ThreadLocal<Connection> transacaoAtual = new ThreadLocal<>();

    public Database(Config config) {
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(config.dbUrl());
        hc.setUsername(config.dbUser());
        hc.setPassword(config.dbPassword());
        hc.setMaximumPoolSize(10);
        this.pool = new HikariDataSource(hc);
    }

    public <R> R comConexao(SqlFunction<Connection, R> acao) {
        try {
            Connection emTransacao = transacaoAtual.get();
            if (emTransacao != null) {
                return acao.aplicar(emTransacao);
            }
            try (Connection conexao = pool.getConnection()) {
                return acao.aplicar(conexao);
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    @Override
    public <T> T executar(Supplier<T> acao) {
        if (transacaoAtual.get() != null) {
            return acao.get(); // já estamos dentro de uma transação: apenas participa dela
        }
        try (Connection conexao = pool.getConnection()) {
            conexao.setAutoCommit(false);
            transacaoAtual.set(conexao);
            try {
                T resultado = acao.get();
                conexao.commit();
                return resultado;
            } catch (RuntimeException | Error e) {
                conexao.rollback();
                throw e;
            } finally {
                transacaoAtual.remove();
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private RuntimeException traduzir(SQLException e) {
        String constraint = null;
        if (e instanceof org.postgresql.util.PSQLException psql && psql.getServerErrorMessage() != null) {
            constraint = psql.getServerErrorMessage().getConstraint();
        }
        if (VIOLACAO_UNICIDADE.equals(e.getSQLState())) {
            String campo = "uq_usuario_email".equals(constraint) ? "e-mail"
                    : "uq_livro_isbn".equals(constraint) ? "ISBN" : "valor";
            return new RegistroDuplicadoException("Já existe um registro com este " + campo + ".");
        }
        if (VIOLACAO_CHAVE_ESTRANGEIRA.equals(e.getSQLState())) {
            return new RemocaoNaoPermitidaException(
                    "Não é possível remover: este registro possui empréstimos associados.");
        }
        return new ErroDeAcessoADadosException("Erro ao acessar o banco de dados.", e);
    }

    @Override
    public void close() {
        pool.close();
    }
}
