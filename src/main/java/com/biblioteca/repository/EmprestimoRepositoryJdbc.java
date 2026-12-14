package com.biblioteca.repository;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.EmprestimoDetalhado;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmprestimoRepositoryJdbc implements EmprestimoRepository {

    private static final String COLUNAS =
            "id, usuario_id, livro_id, data_emprestimo, data_prevista, data_devolucao";

    private final Database db;

    public EmprestimoRepositoryJdbc(Database db) {
        this.db = db;
    }

    @Override
    public Emprestimo salvar(Emprestimo e) {
        return e.getId() == null ? inserir(e) : atualizar(e);
    }

    private Emprestimo inserir(Emprestimo e) {
        String sql = "INSERT INTO emprestimo (usuario_id, livro_id, data_emprestimo, data_prevista, data_devolucao) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, e.getUsuarioId());
                ps.setLong(2, e.getLivroId());
                ps.setDate(3, Date.valueOf(e.getDataEmprestimo()));
                ps.setDate(4, Date.valueOf(e.getDataPrevista()));
                ps.setObject(5, e.getDataDevolucao());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return new Emprestimo(rs.getLong("id"), e.getUsuarioId(), e.getLivroId(),
                            e.getDataEmprestimo(), e.getDataPrevista(), e.getDataDevolucao());
                }
            }
        });
    }

    private Emprestimo atualizar(Emprestimo e) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE emprestimo SET data_devolucao = ? WHERE id = ?")) {
                ps.setObject(1, e.getDataDevolucao());
                ps.setLong(2, e.getId());
                ps.executeUpdate();
                return e;
            }
        });
    }

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT " + COLUNAS + " FROM emprestimo WHERE id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Emprestimo> listarTodos() {
        return db.comConexao(c -> {
            List<Emprestimo> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT " + COLUNAS + " FROM emprestimo ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        });
    }

    @Override
    public int contarAtivosDoUsuario(long usuarioId) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM emprestimo WHERE usuario_id = ? AND data_devolucao IS NULL")) {
                ps.setLong(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        });
    }

    @Override
    public boolean usuarioJaTemLivro(long usuarioId, long livroId) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM emprestimo WHERE usuario_id = ? AND livro_id = ? AND data_devolucao IS NULL")) {
                ps.setLong(1, usuarioId);
                ps.setLong(2, livroId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    @Override
    public List<EmprestimoDetalhado> listarDetalhados(boolean apenasAtivos) {
        String sql = """
                SELECT e.id, e.usuario_id, u.nome AS usuario_nome,
                       e.livro_id, l.titulo AS livro_titulo,
                       e.data_emprestimo, e.data_prevista, e.data_devolucao,
                       GREATEST(0, COALESCE(e.data_devolucao, CURRENT_DATE) - e.data_prevista) AS dias_atraso
                FROM emprestimo e
                JOIN usuario u ON u.id = e.usuario_id
                JOIN livro   l ON l.id = e.livro_id
                """
                + (apenasAtivos ? "WHERE e.data_devolucao IS NULL\n" : "")
                + "ORDER BY e.data_emprestimo DESC, e.id DESC";
        return db.comConexao(c -> {
            List<EmprestimoDetalhado> lista = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new EmprestimoDetalhado(
                            rs.getLong("id"),
                            rs.getLong("usuario_id"),
                            rs.getString("usuario_nome"),
                            rs.getLong("livro_id"),
                            rs.getString("livro_titulo"),
                            rs.getObject("data_emprestimo", LocalDate.class),
                            rs.getObject("data_prevista", LocalDate.class),
                            rs.getObject("data_devolucao", LocalDate.class),
                            rs.getLong("dias_atraso")));
                }
            }
            return lista;
        });
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        return new Emprestimo(
                rs.getLong("id"),
                rs.getLong("usuario_id"),
                rs.getLong("livro_id"),
                rs.getObject("data_emprestimo", LocalDate.class),
                rs.getObject("data_prevista", LocalDate.class),
                rs.getObject("data_devolucao", LocalDate.class));
    }
}
