package com.biblioteca.repository;

import com.biblioteca.model.Multa;
import com.biblioteca.model.MultaDetalhada;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MultaRepositoryJdbc implements MultaRepository {

    private static final String COLUNAS = "id, emprestimo_id, valor, paga, data_geracao";

    private final Database db;

    public MultaRepositoryJdbc(Database db) {
        this.db = db;
    }

    @Override
    public Multa salvar(Multa m) {
        return m.getId() == null ? inserir(m) : atualizar(m);
    }

    private Multa inserir(Multa m) {
        String sql = "INSERT INTO multa (emprestimo_id, valor, paga, data_geracao) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, m.getEmprestimoId());
                ps.setBigDecimal(2, m.getValor());
                ps.setBoolean(3, m.isPaga());
                ps.setObject(4, m.getDataGeracao());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return new Multa(rs.getLong("id"), m.getEmprestimoId(), m.getValor(),
                            m.isPaga(), m.getDataGeracao());
                }
            }
        });
    }

    private Multa atualizar(Multa m) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement("UPDATE multa SET paga = ? WHERE id = ?")) {
                ps.setBoolean(1, m.isPaga());
                ps.setLong(2, m.getId());
                ps.executeUpdate();
                return m;
            }
        });
    }

    @Override
    public Optional<Multa> buscarPorId(Long id) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT " + COLUNAS + " FROM multa WHERE id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Multa> listarTodos() {
        return db.comConexao(c -> {
            List<Multa> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT " + COLUNAS + " FROM multa ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        });
    }

    @Override
    public boolean existeMultaPendenteDoUsuario(long usuarioId) {
        String sql = """
                SELECT 1
                FROM multa m
                JOIN emprestimo e ON e.id = m.emprestimo_id
                WHERE e.usuario_id = ? AND m.paga = FALSE
                LIMIT 1
                """;
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    @Override
    public List<MultaDetalhada> listarDetalhadas() {
        String sql = """
                SELECT m.id, m.emprestimo_id, u.nome AS usuario_nome, l.titulo AS livro_titulo,
                       GREATEST(0, e.data_devolucao - e.data_prevista) AS dias_atraso,
                       m.valor, m.paga, m.data_geracao
                FROM multa m
                JOIN emprestimo e ON e.id = m.emprestimo_id
                JOIN usuario    u ON u.id = e.usuario_id
                JOIN livro      l ON l.id = e.livro_id
                ORDER BY m.paga, m.data_geracao DESC, m.id DESC
                """;
        return db.comConexao(c -> {
            List<MultaDetalhada> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new MultaDetalhada(
                            rs.getLong("id"),
                            rs.getLong("emprestimo_id"),
                            rs.getString("usuario_nome"),
                            rs.getString("livro_titulo"),
                            rs.getLong("dias_atraso"),
                            rs.getBigDecimal("valor"),
                            rs.getBoolean("paga"),
                            rs.getObject("data_geracao", LocalDate.class)));
                }
            }
            return lista;
        });
    }

    private Multa mapear(ResultSet rs) throws SQLException {
        return new Multa(rs.getLong("id"), rs.getLong("emprestimo_id"), rs.getBigDecimal("valor"),
                rs.getBoolean("paga"), rs.getObject("data_geracao", LocalDate.class));
    }
}
